package tn.esprit.progress_dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearnerGoalDetailDTO {
    private Long id;
    private String learnerId;
    private String targetLevel;
    private Double targetScore;
    private LocalDate deadline;
    private String status;
    private LocalDateTime createdAt;

    // Données enrichies dynamiquement via OpenFeign (Exam Simulation)
    private int totalExams;
    private long completedExams;
    private double currentAverageScore;
    private double progressPercentage;
    private List<ExamHistoryDTO> examHistory;
}
