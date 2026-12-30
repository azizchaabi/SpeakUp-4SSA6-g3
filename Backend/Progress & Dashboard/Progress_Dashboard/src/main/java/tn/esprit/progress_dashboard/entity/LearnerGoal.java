package tn.esprit.progress_dashboard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "learner_goals",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_learner_target_level",
                columnNames = {"learner_id", "target_level"}
        )
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearnerGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "learner_id", nullable = false, length = 100)
    private String learnerId;

    @Column(name = "target_level", nullable = false, length = 10)
    private String targetLevel;

    @Column(name = "target_score", nullable = false)
    private Double targetScore;

    @Column(nullable = false)
    private LocalDate deadline;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
