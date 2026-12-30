package tn.esprit.progress_dashboard.exception;

import feign.FeignException;
import feign.Request;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private Request dummyRequest() {
        return Request.create(
                Request.HttpMethod.GET,
                "http://exam-simulation/api/exams/history/learner-01",
                Collections.emptyMap(),
                null,
                StandardCharsets.UTF_8,
                null
        );
    }

    @Test
    void decodeException_returns502BadGateway() {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/exam-history/learner-01");
        DecodeException ex = new DecodeException(200, "Invalid JSON", dummyRequest());

        ResponseEntity<Map<String, Object>> response = handler.handleFeignDecodeException(ex, req);
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals(502, response.getBody().get("status"));
    }

    @Test
    void retryableException_returns503ServiceUnavailable() {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/exam-history/learner-01");
        RetryableException ex = new RetryableException(-1, "Connection refused", Request.HttpMethod.GET, (Long) null, dummyRequest());

        ResponseEntity<Map<String, Object>> response = handler.handleFeignRetryableException(ex, req);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals(503, response.getBody().get("status"));
    }

    @Test
    void feignNotFound_preserves404NotFound() {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/exam-history/unknown");
        FeignException.NotFound ex = new FeignException.NotFound("Not found", dummyRequest(), null, null);

        ResponseEntity<Map<String, Object>> response = handler.handleFeignException(ex, req);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(404, response.getBody().get("status"));
    }
}
