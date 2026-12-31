package tn.esprit.learning_content.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.learning_content.dto.LearningContentEvent;
import tn.esprit.learning_content.dto.PublishContentRequest;
import tn.esprit.learning_content.dto.PublishContentResponse;
import tn.esprit.learning_content.messaging.LearningContentEventPublisher;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/learning-content")
@CrossOrigin(origins = "*")
@Tag(name = "Learning Content Events", description = "Publication de cours, exercices et examens avec notification asynchrone via RabbitMQ")
public class LearningContentController {

    private final LearningContentEventPublisher eventPublisher;

    public LearningContentController(LearningContentEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @PostMapping("/courses/publish")
    @Operation(summary = "Publier un nouveau cours", description = "Envoie un événement asynchrone COURSE_PUBLISHED vers RabbitMQ pour le microservice Notification.")
    public ResponseEntity<PublishContentResponse> publishCourse(@Valid @RequestBody PublishContentRequest request) {
        LearningContentEvent event = buildEvent(request, "COURSE_PUBLISHED", "COURSE", "Nouveau cours publié");
        return ResponseEntity.ok(eventPublisher.publishCourseEvent(event));
    }

    @PostMapping("/exercises/publish")
    @Operation(summary = "Publier un nouvel exercice", description = "Envoie un événement asynchrone EXERCISE_PUBLISHED vers RabbitMQ pour le microservice Notification.")
    public ResponseEntity<PublishContentResponse> publishExercise(@Valid @RequestBody PublishContentRequest request) {
        LearningContentEvent event = buildEvent(request, "EXERCISE_PUBLISHED", "EXERCISE", "Nouvel exercice publié");
        return ResponseEntity.ok(eventPublisher.publishExerciseEvent(event));
    }

    @PostMapping("/exams/publish")
    @Operation(summary = "Publier un nouvel examen", description = "Envoie un événement asynchrone EXAM_PUBLISHED vers RabbitMQ pour le microservice Notification.")
    public ResponseEntity<PublishContentResponse> publishExam(@Valid @RequestBody PublishContentRequest request) {
        LearningContentEvent event = buildEvent(request, "EXAM_PUBLISHED", "EXAM", "Nouvel examen publié");
        return ResponseEntity.ok(eventPublisher.publishExamEvent(event));
    }

    private LearningContentEvent buildEvent(
            PublishContentRequest request,
            String eventType,
            String contentType,
            String label
    ) {
        String contentId = (request.getContentId() != null && !request.getContentId().isBlank())
                ? request.getContentId()
                : contentType.toLowerCase() + "-" + UUID.randomUUID();
        String language = (request.getLanguage() != null && !request.getLanguage().isBlank())
                ? request.getLanguage()
                : "FR";
        String cecrLevel = (request.getCecrLevel() != null && !request.getCecrLevel().isBlank())
                ? request.getCecrLevel()
                : "B1";
        String authorId = (request.getAuthorId() != null && !request.getAuthorId().isBlank())
                ? request.getAuthorId()
                : "trainer-01";

        String notificationMessage = String.format(
                "%s (%s - %s) : %s",
                label,
                language,
                cecrLevel,
                request.getTitle()
        );

        return LearningContentEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .contentId(contentId)
                .contentType(contentType)
                .title(request.getTitle())
                .description(request.getDescription())
                .language(language)
                .cecrLevel(cecrLevel)
                .authorId(authorId)
                .message(notificationMessage)
                .timestamp(Instant.now().toString())
                .build();
    }
}
