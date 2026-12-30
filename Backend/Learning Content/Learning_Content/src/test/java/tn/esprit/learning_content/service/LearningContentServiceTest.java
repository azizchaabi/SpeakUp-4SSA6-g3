package tn.esprit.learning_content.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.learning_content.dto.LearningContentEvent;
import tn.esprit.learning_content.dto.PublishContentRequest;
import tn.esprit.learning_content.dto.PublishContentResponse;
import tn.esprit.learning_content.entity.LearningContentItem;
import tn.esprit.learning_content.exception.ResourceNotFoundException;
import tn.esprit.learning_content.messaging.LearningContentEventPublisher;
import tn.esprit.learning_content.repository.LearningContentRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningContentServiceTest {

    @Mock
    private LearningContentRepository repository;

    @Mock
    private LearningContentEventPublisher eventPublisher;

    private LearningContentService service;

    @BeforeEach
    void setUp() {
        service = new LearningContentService(repository, eventPublisher);
    }

    @Test
    void publishCourse_savesInMySQLThenPublishesRabbitMQEvent() {
        PublishContentRequest request = new PublishContentRequest(
                "course-b2-01",
                "Entretien en anglais",
                "Module oral professionnel",
                "EN",
                "B2",
                "trainer-01"
        );

        when(repository.findByContentCode("course-b2-01")).thenReturn(Optional.empty());
        when(repository.save(any(LearningContentItem.class))).thenAnswer(invocation -> {
            LearningContentItem item = invocation.getArgument(0);
            item.setId(42L);
            return item;
        });
        when(eventPublisher.publishCourseEvent(any(LearningContentEvent.class))).thenAnswer(invocation -> {
            LearningContentEvent evt = invocation.getArgument(0);
            return PublishContentResponse.builder()
                    .status("EVENT_PUBLISHED")
                    .exchange("speakup.events")
                    .routingKey("learning.content.course.published")
                    .publishedToBroker(true)
                    .event(evt)
                    .build();
        });

        PublishContentResponse response = service.publishCourse(request);

        assertEquals(42L, response.getDatabaseId());
        assertTrue(response.isPublishedToBroker());
        assertEquals("COURSE_PUBLISHED", response.getEvent().getEventType());
        assertEquals("course-b2-01", response.getEvent().getContentId());

        ArgumentCaptor<LearningContentItem> savedCaptor = ArgumentCaptor.forClass(LearningContentItem.class);
        verify(repository).save(savedCaptor.capture());
        assertEquals("COURSE", savedCaptor.getValue().getContentType());
        assertTrue(savedCaptor.getValue().getPublished());
        assertNotNull(savedCaptor.getValue().getPublishedAt());
        verify(eventPublisher).publishCourseEvent(any(LearningContentEvent.class));
    }

    @Test
    void getContentById_throwsNotFoundWhenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getContentById(999L));
    }
}
