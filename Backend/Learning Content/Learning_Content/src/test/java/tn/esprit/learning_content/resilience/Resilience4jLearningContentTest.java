package tn.esprit.learning_content.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.learning_content.controller.CoursController;
import tn.esprit.learning_content.dto.LearningContentEvent;
import tn.esprit.learning_content.dto.PublishContentResponse;
import tn.esprit.learning_content.exception.GlobalExceptionHandler;
import tn.esprit.learning_content.messaging.LearningContentEventPublisher;
import tn.esprit.learning_content.service.CoursService;

import java.net.ConnectException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = Resilience4jLearningContentTest.TestConfig.class,
        properties = {
                "eureka.client.enabled=false",
                "resilience4j.retry.instances.rabbitPublisherRetry.waitDuration=10ms"
        }
)
@AutoConfigureMockMvc
class Resilience4jLearningContentTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration(excludeName = {
            "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
            "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
            "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration",
            "org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration"
    })
    @Import({
            LearningContentEventPublisher.class,
            CoursController.class,
            GlobalExceptionHandler.class
    })
    static class TestConfig {
    }

    @Autowired
    private LearningContentEventPublisher eventPublisher;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired
    private RateLimiterRegistry rateLimiterRegistry;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @MockitoBean
    private CoursService coursService;

    @BeforeEach
    void setUp() {
        reset(rabbitTemplate, coursService);
        circuitBreakerRegistry.circuitBreaker("rabbitPublisherCB").reset();
    }

    private LearningContentEvent sampleEvent() {
        return LearningContentEvent.builder()
                .eventId("evt-1")
                .eventType("COURSE_PUBLISHED")
                .contentId("course-1")
                .contentType("COURSE")
                .title("Anglais B2")
                .build();
    }

    @Test
    void retry_retriesUpTo3TimesAndSucceedsOnThirdAttempt() {
        AmqpConnectException brokerError = new AmqpConnectException(new ConnectException("Connection refused"));
        doThrow(brokerError)
                .doThrow(brokerError)
                .doNothing()
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        PublishContentResponse response = eventPublisher.publishCourseEvent(sampleEvent());

        assertTrue(response.isPublishedToBroker());
        assertEquals("EVENT_PUBLISHED", response.getStatus());
        verify(rabbitTemplate, times(3)).convertAndSend(anyString(), anyString(), any(Object.class));
        assertEquals(CircuitBreaker.State.CLOSED, circuitBreakerRegistry.circuitBreaker("rabbitPublisherCB").getState());
    }

    @Test
    void circuitBreaker_opensAfter4FailuresAndTriggersInstantCircuitOpenFallback() {
        AmqpConnectException brokerError = new AmqpConnectException(new ConnectException("RabbitMQ down"));
        doThrow(brokerError)
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        for (int i = 0; i < 4; i++) {
            PublishContentResponse resp = eventPublisher.publishCourseEvent(sampleEvent());
            assertFalse(resp.isPublishedToBroker());
            assertEquals("BROKER_UNAVAILABLE_FALLBACK", resp.getStatus());
        }

        // 4 calls x 3 retry attempts = 12 attempts total
        verify(rabbitTemplate, times(12)).convertAndSend(anyString(), anyString(), any(Object.class));

        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("rabbitPublisherCB");
        assertEquals(CircuitBreaker.State.OPEN, cb.getState());

        // 5th call: circuit is OPEN -> instant fallback, NO call to RabbitTemplate
        PublishContentResponse fifthResp = eventPublisher.publishCourseEvent(sampleEvent());
        assertFalse(fifthResp.isPublishedToBroker());
        assertEquals("CIRCUIT_OPEN_FALLBACK", fifthResp.getStatus());
        verify(rabbitTemplate, times(12)).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    void rateLimiter_allows5RequestsAndReturns429OnSixthCall() throws Exception {
        when(coursService.listerCours(null, null, null)).thenReturn(List.of());
        assertTrue(rateLimiterRegistry.find("coursApiLimiter").isPresent());

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(get("/api/cours"))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/api/cours"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.error").value("Too Many Requests"));
    }

    @Test
    void actuator_exposesCircuitBreakersAndEventsEndpoints() throws Exception {
        mockMvc.perform(get("/actuator/circuitbreakers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.circuitBreakers.rabbitPublisherCB.state").exists());

        mockMvc.perform(get("/actuator/circuitbreakerevents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.circuitBreakerEvents").isArray());
    }
}
