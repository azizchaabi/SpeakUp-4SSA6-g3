package tn.esprit.progress_dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamProgressSummaryDTO {
    private String learnerId;
    private int totalExams;
    private long completedExams;
    private double averageScore;
    private LocalDateTime lastExamDate;
    private List<ExamHistoryDTO> exams;
}
