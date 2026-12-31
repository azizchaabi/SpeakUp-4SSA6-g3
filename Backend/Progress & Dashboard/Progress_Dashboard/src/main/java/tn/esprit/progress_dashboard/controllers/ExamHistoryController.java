package tn.esprit.progress_dashboard.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.progress_dashboard.client.ExamSimulationClient;
import tn.esprit.progress_dashboard.dto.ExamHistoryDTO;
import tn.esprit.progress_dashboard.dto.ExamProgressSummaryDTO;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/exam-history")
@CrossOrigin(origins = "*")
@Tag(name = "Exam History (Progress & Dashboard)", description = "Communication synchrone REST/OpenFeign entre Progress & Dashboard et Exam Simulation")
public class ExamHistoryController {

    private final ExamSimulationClient examSimulationClient;

    public ExamHistoryController(ExamSimulationClient examSimulationClient) {
        this.examSimulationClient = examSimulationClient;
    }

    @GetMapping
    @Operation(summary = "Récupérer tout l'historique des examens depuis Exam Simulation")
    public ResponseEntity<List<ExamHistoryDTO>> getAllExamHistory() {
        return ResponseEntity.ok(examSimulationClient.getAllExamHistory());
    }

    @GetMapping("/{learnerId}")
    @Operation(summary = "Récupérer l'historique des examens d'un apprenant", description = "Appelle Exam Simulation en synchrone via Eureka/OpenFeign.")
    public ResponseEntity<List<ExamHistoryDTO>> getLearnerExamHistory(@PathVariable String learnerId) {
        return ResponseEntity.ok(examSimulationClient.getLearnerExamHistory(learnerId));
    }

    @GetMapping("/{learnerId}/summary")
    @Operation(summary = "Consolider la progression d'examens d'un apprenant", description = "Agrège le nombre d'examens, la moyenne et la dernière activité à partir de Exam Simulation.")
    public ResponseEntity<ExamProgressSummaryDTO> getLearnerExamSummary(@PathVariable String learnerId) {
        List<ExamHistoryDTO> exams = examSimulationClient.getLearnerExamHistory(learnerId);

        long completedExams = exams.stream()
                .filter(e -> "COMPLETED".equalsIgnoreCase(e.getStatus()))
                .count();

        double averageScore = exams.stream()
                .map(ExamHistoryDTO::getScore)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        averageScore = Math.round(averageScore * 10.0) / 10.0;

        LocalDateTime lastExamDate = exams.stream()
                .map(ExamHistoryDTO::getExamDate)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);

        ExamProgressSummaryDTO summary = ExamProgressSummaryDTO.builder()
                .learnerId(learnerId)
                .totalExams(exams.size())
                .completedExams(completedExams)
                .averageScore(averageScore)
                .lastExamDate(lastExamDate)
                .exams(exams)
                .build();

        return ResponseEntity.ok(summary);
    }
}
