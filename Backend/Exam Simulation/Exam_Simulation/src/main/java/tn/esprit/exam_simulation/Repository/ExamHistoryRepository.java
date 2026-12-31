
package tn.esprit.exam_simulation.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.exam_simulation.Entity.ExamHistory;

import java.util.List;

public interface ExamHistoryRepository
        extends JpaRepository<ExamHistory, String> {

    List<ExamHistory> findByLearnerIdIgnoreCase(String learnerId);
}
