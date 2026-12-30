package tn.esprit.evaluation_feedback.service;

import tn.esprit.evaluation_feedback.dto.SpeechAnalysisEvent;
import tn.esprit.evaluation_feedback.messaging.EvaluationProducer;
import tn.esprit.evaluation_feedback.client.OralPracticeClient;
import tn.esprit.evaluation_feedback.dto.EvaluationDetails;
import tn.esprit.evaluation_feedback.dto.EvaluationRequest;
import tn.esprit.evaluation_feedback.dto.EvaluationResponse;
import tn.esprit.evaluation_feedback.entity.*;
import tn.esprit.evaluation_feedback.exception.BusinessException;
import tn.esprit.evaluation_feedback.exception.NotFoundException;
import tn.esprit.evaluation_feedback.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EvaluationService {
    private final EvaluationRepository repository;
    private final OralPracticeClient oralPractice;
    private final EvaluationProducer producer;

    public EvaluationResponse create(EvaluationRequest request) {
        // Règle 1 : un enregistrement n'a qu'une seule évaluation
        if (repository.existsByRecordingId(request.recordingId())) {
            throw new BusinessException("Cet enregistrement est déjà évalué");
        }
        // Appel synchrone : l'apprenant doit avoir au moins une session orale
        if (oralPractice.history(request.learnerId()).isEmpty()) {
            throw new NotFoundException("Aucune session orale pour : " + request.learnerId());
        }
        Evaluation evaluation = new Evaluation();
        apply(evaluation, request);
        return EvaluationResponse.from(repository.save(evaluation));
    }

    @Transactional(readOnly = true)
    public List<EvaluationResponse> findAll(String learnerId) {
        List<Evaluation> list = learnerId == null ? repository.findAll() : repository.findByLearnerId(learnerId);
        return list.stream().map(EvaluationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EvaluationResponse findById(Long id) {
        return EvaluationResponse.from(get(id));
    }

    @Transactional(readOnly = true)
    public EvaluationDetails details(Long id) {
        Evaluation evaluation = get(id);
        return new EvaluationDetails(EvaluationResponse.from(evaluation),
                oralPractice.history(evaluation.getLearnerId()));
    }

    public EvaluationResponse update(Long id, EvaluationRequest request) {
        Evaluation evaluation = getModifiable(id);
        if (!evaluation.getRecordingId().equals(request.recordingId())
                && repository.existsByRecordingId(request.recordingId())) {
            throw new BusinessException("Cet enregistrement est déjà évalué");
        }
        apply(evaluation, request);
        return EvaluationResponse.from(evaluation);
    }

    public EvaluationResponse validate(Long id) {
        Evaluation evaluation = getModifiable(id);
        // Règle 3 : on ne valide qu'une évaluation terminée
        if (evaluation.getStatus() != EvaluationStatus.COMPLETED) {
            throw new BusinessException("Seule une évaluation terminée peut être validée");
        }
        evaluation.setStatus(EvaluationStatus.VALIDATED);
        producer.send("Évaluation validée pour " + evaluation.getLearnerId()
                + " : niveau " + evaluation.getEstimatedLevel());
        return EvaluationResponse.from(evaluation);
    }

    // Évaluation créée automatiquement à partir d'un message RabbitMQ
    public void createFromAnalysis(SpeechAnalysisEvent event) {
        // Idempotence : un message reçu deux fois ne crée pas de doublon
        if (repository.existsByRecordingId(event.recordingId())) {
            return;
        }
        Evaluation evaluation = new Evaluation();
        apply(evaluation, new EvaluationRequest(event.recordingId(), event.userId(),
                Language.valueOf(event.language().toUpperCase()), null, null, event.overallScore()));
        repository.save(evaluation);
    }

    public void delete(Long id) {
        repository.delete(getModifiable(id));
    }

    private Evaluation get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Évaluation introuvable : " + id));
    }

    // Règle 2 : une évaluation validée ne peut plus être modifiée ni supprimée
    private Evaluation getModifiable(Long id) {
        Evaluation evaluation = get(id);
        if (evaluation.getStatus() == EvaluationStatus.VALIDATED) {
            throw new BusinessException("Une évaluation validée n'est plus modifiable");
        }
        return evaluation;
    }

    private void apply(Evaluation e, EvaluationRequest r) {
        e.setRecordingId(r.recordingId());
        e.setLearnerId(r.learnerId());
        e.setLanguage(r.language());
        e.setTargetLevel(r.targetLevel());
        e.setTranscription(r.transcription());
        e.setGlobalScore(r.globalScore());
        e.setEstimatedLevel(level(r.globalScore()));
        e.setStatus(r.globalScore() == null ? EvaluationStatus.PENDING : EvaluationStatus.COMPLETED);
    }

    // Règle 4 : niveau CECRL estimé à partir de la note (seuils à ajuster)
    private CecrlLevel level(Double score) {
        if (score == null) return null;
        if (score >= 85) return CecrlLevel.C2;
        if (score >= 70) return CecrlLevel.C1;
        if (score >= 55) return CecrlLevel.B2;
        return CecrlLevel.B1;
    }
}
