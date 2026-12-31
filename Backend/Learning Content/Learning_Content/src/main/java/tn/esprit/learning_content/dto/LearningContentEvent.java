package tn.esprit.learning_content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningContentEvent {
    private String eventId;
    private String eventType;
    private String contentId;
    private String contentType;
    private String title;
    private String description;
    private String language;
    private String cecrLevel;
    private String authorId;
    private String message;
    private String timestamp;
}
