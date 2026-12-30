package tn.esprit.evaluation_feedback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.evaluation_feedback.entity.Feedback;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByUserIdOrderByCreatedAtDesc(String userId);
}
