package tn.esprit.learning_content.service;

import org.springframework.stereotype.Service;
import tn.esprit.learning_content.dto.LearningContentEvent;
import tn.esprit.learning_content.dto.PublishContentRequest;
import tn.esprit.learning_content.dto.PublishContentResponse;
import tn.esprit.learning_content.entity.LearningContentItem;
import tn.esprit.learning_content.exception.ResourceNotFoundException;
import tn.esprit.learning_content.messaging.LearningContentEventPublisher;
import tn.esprit.learning_content.repository.LearningContentRepository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LearningContentService {

    private final LearningContentRepository learningContentRepository;
    private final LearningContentEventPublisher eventPublisher;

    public LearningContentService(
            LearningContentRepository learningContentRepository,
            LearningContentEventPublisher eventPublisher
    ) {
        this.learningContentRepository = learningContentRepository;
        this.eventPublisher = eventPublisher;
    }

    public PublishContentResponse publishCourse(PublishContentRequest request) {
        return persistAndPublish(request, "COURSE_PUBLISHED", "COURSE", "Nouveau cours publié");
    }

    public PublishContentResponse publishExercise(PublishContentRequest request) {
        return persistAndPublish(request, "EXERCISE_PUBLISHED", "EXERCISE", "Nouvel exercice publié");
    }

    public PublishContentResponse publishExam(PublishContentRequest request) {
        return persistAndPublish(request, "EXAM_PUBLISHED", "EXAM", "Nouvel examen publié");
    }

    public List<LearningContentItem> getAllContents(String contentType, String cecrLevel) {
        boolean hasType = contentType != null && !contentType.isBlank();
        boolean hasLevel = cecrLevel != null && !cecrLevel.isBlank();

        if (hasType && hasLevel) {
            return learningContentRepository.findByContentTypeIgnoreCaseAndCecrLevelIgnoreCase(contentType, cecrLevel);
        }
        if (hasType) {
            return learningContentRepository.findByContentTypeIgnoreCase(contentType);
        }
        if (hasLevel) {
            return learningContentRepository.findByCecrLevelIgnoreCase(cecrLevel);
        }
        return learningContentRepository.findAll();
    }

    public LearningContentItem getContentById(Long id) {
        return learningContentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contenu pédagogique introuvable avec id=" + id));
    }

    public LearningContentItem updateContent(Long id, PublishContentRequest request) {
        LearningContentItem existing = getContentById(id);
        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        if (request.getLanguage() != null && !request.getLanguage().isBlank()) {
            existing.setLanguage(request.getLanguage());
        }
        if (request.getCecrLevel() != null && !request.getCecrLevel().isBlank()) {
            existing.setCecrLevel(request.getCecrLevel());
        }
        if (request.getAuthorId() != null && !request.getAuthorId().isBlank()) {
            existing.setAuthorId(request.getAuthorId());
        }
        return learningContentRepository.save(existing);
    }

    public void deleteContent(Long id) {
        LearningContentItem existing = getContentById(id);
        learningContentRepository.delete(existing);
    }

    private PublishContentResponse persistAndPublish(
            PublishContentRequest request,
            String eventType,
            String contentType,
            String label
    ) {
        String contentCode = resolveUniqueContentCode(request.getContentId(), contentType);
        String language = (request.getLanguage() != null && !request.getLanguage().isBlank())
                ? request.getLanguage()
                : "FR";
        String cecrLevel = (request.getCecrLevel() != null && !request.getCecrLevel().isBlank())
                ? request.getCecrLevel()
                : "B1";
        String authorId = (request.getAuthorId() != null && !request.getAuthorId().isBlank())
                ? request.getAuthorId()
                : "trainer-01";

        // 1. Sauvegarde persistante en MySQL (Workshop RabbitMQ)
        LearningContentItem entity = LearningContentItem.builder()
                .contentCode(contentCode)
                .contentType(contentType)
                .title(request.getTitle())
                .description(request.getDescription())
                .language(language)
                .cecrLevel(cecrLevel)
                .authorId(authorId)
                .published(true)
                .publishedAt(LocalDateTime.now())
                .build();

        LearningContentItem saved = learningContentRepository.save(entity);

        // 2. Construction de l'événement métier à partir de l'entité sauvegardée
        String notificationMessage = String.format(
                "%s (%s - %s) : %s",
                label,
                saved.getLanguage(),
                saved.getCecrLevel(),
                saved.getTitle()
        );

        LearningContentEvent event = LearningContentEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .contentId(saved.getContentCode())
                .contentType(saved.getContentType())
                .title(saved.getTitle())
                .description(saved.getDescription())
                .language(saved.getLanguage())
                .cecrLevel(saved.getCecrLevel())
                .authorId(saved.getAuthorId())
                .message(notificationMessage)
                .timestamp(Instant.now().toString())
                .build();

        // 3. Publication asynchrone dans RabbitMQ
        PublishContentResponse response = switch (contentType) {
            case "COURSE" -> eventPublisher.publishCourseEvent(event);
            case "EXERCISE" -> eventPublisher.publishExerciseEvent(event);
            default -> eventPublisher.publishExamEvent(event);
        };
        response.setDatabaseId(saved.getId());
        return response;
    }

    private String resolveUniqueContentCode(String requestedCode, String contentType) {
        if (requestedCode != null && !requestedCode.isBlank()) {
            if (learningContentRepository.findByContentCode(requestedCode).isEmpty()) {
                return requestedCode;
            }
            return requestedCode + "-" + UUID.randomUUID().toString().substring(0, 6);
        }
        return contentType.toLowerCase() + "-" + UUID.randomUUID();
    }
}
