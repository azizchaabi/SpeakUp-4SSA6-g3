
package tn.esprit.exam_simulation.Service;

import org.springframework.stereotype.Service;
import tn.esprit.exam_simulation.Entity.ExamHistory;
import tn.esprit.exam_simulation.Repository.ExamHistoryRepository;
import tn.esprit.exam_simulation.dto.ExamHistoryDTO;

import java.util.List;
import java.util.UUID;

@Service
public class ExamHistoryService {

    private final ExamHistoryRepository repository;

    public ExamHistoryService(ExamHistoryRepository repository) {
        this.repository = repository;
    }

    public List<ExamHistoryDTO> getAllExamHistory() {
        return repository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ExamHistoryDTO> getLearnerExamHistory(String learnerId) {
        return repository.findByLearnerIdIgnoreCase(learnerId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public ExamHistoryDTO recordExamHistory(ExamHistoryDTO request) {

        ExamHistory exam = new ExamHistory();

        exam.setExamId(
                request.getExamId() != null && !request.getExamId().isBlank()
                        ? request.getExamId()
                        : "exam-" + UUID.randomUUID().toString().substring(0, 8)
        );

        exam.setLearnerId(
                request.getLearnerId() != null && !request.getLearnerId().isBlank()
                        ? request.getLearnerId() : "learner-01"
        );

        exam.setTitle(
                request.getTitle() != null && !request.getTitle().isBlank()
                        ? request.getTitle() : "Simulation Examen Oral SpeakUP"
        );

        exam.setLevel(
                request.getLevel() != null && !request.getLevel().isBlank()
                        ? request.getLevel() : "B2"
        );

        exam.setLanguage(
                request.getLanguage() != null && !request.getLanguage().isBlank()
                        ? request.getLanguage() : "FR"
        );

        exam.setStatus(
                request.getStatus() != null && !request.getStatus().isBlank()
                        ? request.getStatus() : "COMPLETED"
        );

        exam.setScore(request.getScore() != null ? request.getScore() : 82.0);

        exam.setDurationMinutes(
                request.getDurationMinutes() != null
                        ? request.getDurationMinutes() : 15
        );

        exam.setFeedback(
                request.getFeedback() != null && !request.getFeedback().isBlank()
                        ? request.getFeedback()
                        : "Simulation terminée avec succès."
        );

        exam.setExamDate(
                request.getExamDate() != null
                        ? request.getExamDate()
                        : java.time.LocalDateTime.now()
        );

        ExamHistory saved = repository.save(exam);

        return toDTO(saved);
    }

    private ExamHistoryDTO toDTO(ExamHistory exam) {
        return new ExamHistoryDTO(
                exam.getExamId(),
                exam.getLearnerId(),
                exam.getTitle(),
                exam.getLevel(),
                exam.getLanguage(),
                exam.getStatus(),
                exam.getScore(),
                exam.getDurationMinutes(),
                exam.getFeedback(),
                exam.getExamDate()
        );
    }
}

