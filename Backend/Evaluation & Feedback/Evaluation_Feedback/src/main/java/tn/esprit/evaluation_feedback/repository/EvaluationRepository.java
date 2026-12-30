package tn.esprit.evaluation_feedback.repository;

import tn.esprit.evaluation_feedback.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    boolean existsByRecordingId(String recordingId);
    List<Evaluation> findByLearnerId(String learnerId);
}
