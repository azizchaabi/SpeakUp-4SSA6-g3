package tn.esprit.progress_dashboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.progress_dashboard.entity.LearnerGoal;

import java.util.List;

public interface LearnerGoalRepository extends JpaRepository<LearnerGoal, Long> {

    boolean existsByLearnerIdIgnoreCaseAndTargetLevelIgnoreCase(String learnerId, String targetLevel);

    List<LearnerGoal> findByLearnerIdIgnoreCase(String learnerId);

    List<LearnerGoal> findByStatusIgnoreCase(String status);

    List<LearnerGoal> findByLearnerIdIgnoreCaseAndStatusIgnoreCase(String learnerId, String status);
}
