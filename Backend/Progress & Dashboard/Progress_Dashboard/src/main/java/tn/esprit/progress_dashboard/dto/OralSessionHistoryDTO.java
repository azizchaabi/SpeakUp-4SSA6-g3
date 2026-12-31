package tn.esprit.progress_dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OralSessionHistoryDTO {

    private String sessionId;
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