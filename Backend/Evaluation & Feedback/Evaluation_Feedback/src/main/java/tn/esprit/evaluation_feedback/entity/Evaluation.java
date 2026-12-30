package tn.esprit.evaluation_feedback.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Evaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String recordingId;

    @Column(nullable = false)
    private String learnerId;

    @Enumerated(EnumType.STRING)
    private Language language;

    @Enumerated(EnumType.STRING)
    private CecrlLevel targetLevel;

    @Enumerated(EnumType.STRING)
    private CecrlLevel estimatedLevel;

    @Column(columnDefinition = "TEXT")
    private String transcription;

    private Double globalScore;

    @Enumerated(EnumType.STRING)
    private EvaluationStatus status;

    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
