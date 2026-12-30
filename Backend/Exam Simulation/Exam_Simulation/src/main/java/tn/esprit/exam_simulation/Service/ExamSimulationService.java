package tn.esprit.exam_simulation.Service;

import org.springframework.stereotype.Service;
import tn.esprit.exam_simulation.Client.SpeechAnalysisClient;
import tn.esprit.exam_simulation.DTO.SpeechAnalyzeRequest;
import tn.esprit.exam_simulation.DTO.SpeechAnalyzeResponse;
import tn.esprit.exam_simulation.DTO.ExamSubmittedEvent;
import tn.esprit.exam_simulation.Producer.ExamEventProducer;

import java.time.Instant;

@Service
public class ExamSimulationService {

    private final SpeechAnalysisClient speechAnalysisClient;
    private final ExamEventProducer examEventProducer;

    public ExamSimulationService(
            SpeechAnalysisClient speechAnalysisClient,
            ExamEventProducer examEventProducer) {

        this.speechAnalysisClient = speechAnalysisClient;
        this.examEventProducer = examEventProducer;
    }

    // Communication synchrone - OpenFeign
    public SpeechAnalyzeResponse analyzeSpeech(
            SpeechAnalyzeRequest request) {

        return speechAnalysisClient.analyzeSpeech(request);
    }

    // Communication asynchrone - RabbitMQ
    public ExamSubmittedEvent submitExam(
            String examId,
            String sessionId,
            String userId) {

        ExamSubmittedEvent event = new ExamSubmittedEvent(
                "EXAM_SUBMITTED",
                examId,
                sessionId,
                userId,
                "SUBMITTED",
                "Votre examen a été soumis avec succès.",
                Instant.now().toString()
        );

        examEventProducer.publishExamSubmitted(event);

        return event;
    }
}