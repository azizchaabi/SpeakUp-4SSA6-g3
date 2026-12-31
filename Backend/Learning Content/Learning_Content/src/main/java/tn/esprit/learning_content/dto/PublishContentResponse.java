package tn.esprit.learning_content.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublishContentResponse {
    private String status;
    private String exchange;
    private String routingKey;
    private boolean publishedToBroker;
    private LearningContentEvent event;
}
