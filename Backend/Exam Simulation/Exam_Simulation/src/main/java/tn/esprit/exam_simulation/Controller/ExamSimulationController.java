package tn.esprit.exam_simulation.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.exam_simulation.DTO.SpeechAnalyzeRequest;
import tn.esprit.exam_simulation.DTO.SpeechAnalyzeResponse;
import tn.esprit.exam_simulation.DTO.ExamSubmittedEvent;
import tn.esprit.exam_simulation.Service.ExamSimulationService;

@RestController
@RequestMapping("/api/Hello")
public class ExamSimulationController {

    private final ExamSimulationService examSimulationService;

    public ExamSimulationController(
            ExamSimulationService examSimulationService) {

        this.examSimulationService = examSimulationService;
    }

    // Communication synchrone
    @PostMapping("/analyze")
    public SpeechAnalyzeResponse analyzeSpeech(
            @RequestBody SpeechAnalyzeRequest request) {

        return examSimulationService.analyzeSpeech(request);
    }

    // Communication asynchrone
    @PostMapping("/submit")
    public ResponseEntity<ExamSubmittedEvent> submitExam(
            @RequestParam("examId") String examId,
            @RequestParam("sessionId") String sessionId,
            @RequestParam("userId") String userId) {

        ExamSubmittedEvent event =
                examSimulationService.submitExam(
                        examId,
                        sessionId,
                        userId
                );

        return ResponseEntity.accepted().body(event);
    }
}