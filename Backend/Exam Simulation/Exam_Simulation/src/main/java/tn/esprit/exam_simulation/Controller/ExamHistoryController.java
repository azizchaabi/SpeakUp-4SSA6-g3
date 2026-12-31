
package tn.esprit.exam_simulation.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.exam_simulation.Service.ExamHistoryService;
import tn.esprit.exam_simulation.dto.ExamHistoryDTO;

import java.util.List;

@RestController
@RequestMapping("/api/exams/history")
@CrossOrigin(origins = "*")
@Tag(name = "Exam History",
     description = "Historique des simulations d'examens")
public class ExamHistoryController {

    private final ExamHistoryService examHistoryService;

    public ExamHistoryController(ExamHistoryService examHistoryService) {
        this.examHistoryService = examHistoryService;
    }

    @GetMapping
    @Operation(summary = "Lister tout l'historique des examens")
    public ResponseEntity<List<ExamHistoryDTO>> getAllExamHistory() {
        return ResponseEntity.ok(
                examHistoryService.getAllExamHistory()
        );
    }

    @GetMapping("/{learnerId}")
    @Operation(summary = "Récupérer l'historique des examens d'un apprenant")
    public ResponseEntity<List<ExamHistoryDTO>> getLearnerExamHistory(
            @PathVariable String learnerId) {

        return ResponseEntity.ok(
                examHistoryService.getLearnerExamHistory(learnerId)
        );
    }

    @PostMapping
    @Operation(summary = "Enregistrer une simulation d'examen")
    public ResponseEntity<ExamHistoryDTO> recordExamHistory(
            @RequestBody ExamHistoryDTO request) {

        ExamHistoryDTO saved =
                examHistoryService.recordExamHistory(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
