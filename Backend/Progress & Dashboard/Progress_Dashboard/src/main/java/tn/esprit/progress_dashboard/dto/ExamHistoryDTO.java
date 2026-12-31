package tn.esprit.progress_dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamHistoryDTO {
    private String examId;
    private String learnerId;
    private String title;
    private String level;
    private String language;
    private String status;
    private Double score;
    private Integer durationMinutes;
    private String feedback;
    private LocalDateTime examDate;
}
