package tn.esprit.evaluation_feedback.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import tn.esprit.evaluation_feedback.repository.EvaluationRepository;

@Component
public class EvaluationHealthIndicator implements HealthIndicator {
    private final EvaluationRepository repository;

    public EvaluationHealthIndicator(EvaluationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Health health() {
        try {
            return Health.up().withDetail("evaluations", repository.count()).build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}