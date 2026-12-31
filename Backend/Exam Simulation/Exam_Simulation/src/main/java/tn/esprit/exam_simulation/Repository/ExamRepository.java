package tn.esprit.exam_simulation.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.exam_simulation.Entity.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {
}
