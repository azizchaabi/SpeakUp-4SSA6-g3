package com.speakup.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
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
