package com.speakup.oralpractice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "oral_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OralSession {

    @Id
    @Column(name = "session_id")
    private String sessionId;

    @Column(nullable = false)
    private String userId;

    private String language;

    private Double pronunciationScore;

    private Double fluencyScore;

    private Double intonationScore;

    private Double overallScore;

    private String feedback;

    private Boolean isSimulated;

    private LocalDateTime completedAt;
}