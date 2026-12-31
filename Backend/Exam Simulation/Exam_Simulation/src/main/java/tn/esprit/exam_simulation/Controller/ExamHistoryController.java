package tn.esprit.exam_simulation.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.exam_simulation.dto.ExamHistoryDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/exams/history")
@CrossOrigin(origins = "*")
@Tag(name = "Exam History", description = "Historique des simulations d'examens consommé de façon synchrone par Progress & Dashboard")
public class ExamHistoryController {

    private final List<ExamHistoryDTO> examHistoryStore = new CopyOnWriteArrayList<>();

    public ExamHistoryController() {
        examHistoryStore.add(new ExamHistoryDTO(
                "exam-001",
                "learner-01",
                "Simulation Examen Oral DELF B2",
                "B2",
                "FR",
                "COMPLETED",
                84.5,
                15,
                "Excellente structuration de l'exposé et prononciation fluide.",
                LocalDateTime.now().minusDays(3)
        ));
        examHistoryStore.add(new ExamHistoryDTO(
                "exam-002",
                "learner-01",
                "Mock Speaking Exam IELTS B2",
                "B2",
                "EN",
                "COMPLETED",
                79.0,
                20,
                "Good fluency and vocabulary range. Work on sentence intonation.",
                LocalDateTime.now().minusDays(1)
        ));
        examHistoryStore.add(new ExamHistoryDTO(
                "exam-003",
                "learner-02",
                "Simulation Examen Oral C1",
                "C1",
                "FR",
                "COMPLETED",
                91.0,
                25,
                "Très bonne maîtrise linguistique et argumentation nuancée.",
                LocalDateTime.now().minusHours(6)
        ));
    }

    @GetMapping
    @Operation(summary = "Lister tout l'historique des examens", description = "Retourne l'ensemble des simulations d'examens enregistrées.")
    public ResponseEntity<List<ExamHistoryDTO>> getAllExamHistory() {
        return ResponseEntity.ok(List.copyOf(examHistoryStore));
    }

    @GetMapping("/{learnerId}")
    @Operation(summary = "Récupérer l'historique des examens d'un apprenant", description = "Endpoint appelé en synchrone (OpenFeign) par Progress & Dashboard.")
    public ResponseEntity<List<ExamHistoryDTO>> getLearnerExamHistory(@PathVariable String learnerId) {
        List<ExamHistoryDTO> learnerExams = examHistoryStore.stream()
                .filter(exam -> learnerId.equalsIgnoreCase(exam.getLearnerId()))
                .toList();
        return ResponseEntity.ok(learnerExams);
    }

    @PostMapping
    @Operation(summary = "Enregistrer une simulation d'examen dans l'historique", description = "Ajoute un nouvel examen complété afin qu'il soit immédiatement visible dans Progress & Dashboard.")
    public ResponseEntity<ExamHistoryDTO> recordExamHistory(@RequestBody ExamHistoryDTO request) {
        String examId = (request.getExamId() != null && !request.getExamId().isBlank())
                ? request.getExamId()
                : "exam-" + UUID.randomUUID().toString().substring(0, 8);
        String learnerId = (request.getLearnerId() != null && !request.getLearnerId().isBlank())
                ? request.getLearnerId()
                : "learner-01";
        String title = (request.getTitle() != null && !request.getTitle().isBlank())
                ? request.getTitle()
                : "Simulation Examen Oral SpeakUP";
        String level = (request.getLevel() != null && !request.getLevel().isBlank())
                ? request.getLevel()
                : "B2";
        String language = (request.getLanguage() != null && !request.getLanguage().isBlank())
                ? request.getLanguage()
                : "FR";
        String status = (request.getStatus() != null && !request.getStatus().isBlank())
                ? request.getStatus()
                : "COMPLETED";
        Double score = request.getScore() != null ? request.getScore() : 82.0;
        Integer duration = request.getDurationMinutes() != null ? request.getDurationMinutes() : 15;
        String feedback = (request.getFeedback() != null && !request.getFeedback().isBlank())
                ? request.getFeedback()
                : "Simulation terminée avec succès.";
        LocalDateTime examDate = request.getExamDate() != null ? request.getExamDate() : LocalDateTime.now();

        ExamHistoryDTO saved = new ExamHistoryDTO(
                examId,
                learnerId,
                title,
                level,
                language,
                status,
                score,
                duration,
                feedback,
                examDate
        );
        examHistoryStore.add(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
