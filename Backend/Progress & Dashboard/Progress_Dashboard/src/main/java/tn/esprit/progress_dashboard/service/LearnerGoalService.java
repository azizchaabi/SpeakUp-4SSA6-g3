package tn.esprit.progress_dashboard.service;

import org.springframework.stereotype.Service;
import tn.esprit.progress_dashboard.client.ExamSimulationClient;
import tn.esprit.progress_dashboard.dto.ExamHistoryDTO;
import tn.esprit.progress_dashboard.dto.LearnerGoalDetailDTO;
import tn.esprit.progress_dashboard.dto.LearnerGoalRequest;
import tn.esprit.progress_dashboard.entity.LearnerGoal;
import tn.esprit.progress_dashboard.exception.BadRequestException;
import tn.esprit.progress_dashboard.exception.BusinessConflictException;
import tn.esprit.progress_dashboard.exception.ResourceNotFoundException;
import tn.esprit.progress_dashboard.repository.LearnerGoalRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class LearnerGoalService {

    private static final Set<String> VALID_LEVELS = Set.of("B1", "B2", "C1", "C2");
    private static final Set<String> VALID_STATUSES = Set.of("IN_PROGRESS", "ACHIEVED", "EXPIRED");

    private final LearnerGoalRepository goalRepository;
    private final ExamSimulationClient examSimulationClient;

    public LearnerGoalService(
            LearnerGoalRepository goalRepository,
            ExamSimulationClient examSimulationClient
    ) {
        this.goalRepository = goalRepository;
        this.examSimulationClient = examSimulationClient;
    }

    public LearnerGoal createGoal(LearnerGoalRequest request) {
        String normalizedLevel = normalizeAndValidateLevel(request.getTargetLevel());
        validateScore(request.getTargetScore());

        LocalDate deadline = request.getDeadline() != null
                ? request.getDeadline()
                : LocalDate.now().plusDays(30);

        // Règle 1 (400 Bad Request) : la date limite ne peut pas être dans le passé
        if (deadline.isBefore(LocalDate.now())) {
            throw new BadRequestException("La date limite (deadline) ne peut pas être dans le passé.");
        }

        // Règle 2 (404 Not Found via OpenFeign) : l'apprenant doit être connu dans Exam Simulation
        List<ExamHistoryDTO> learnerExams = examSimulationClient.getLearnerExamHistory(request.getLearnerId());
        if (learnerExams == null || learnerExams.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Aucun historique d'examen trouvé dans Exam Simulation pour l'apprenant '" + request.getLearnerId() + "'."
            );
        }

        // Règle 3 (409 Conflict) : unicité du couple (learnerId, targetLevel)
        if (goalRepository.existsByLearnerIdIgnoreCaseAndTargetLevelIgnoreCase(request.getLearnerId(), normalizedLevel)) {
            throw new BusinessConflictException(
                    "Un objectif existe déjà pour l'apprenant '" + request.getLearnerId()
                            + "' au niveau '" + normalizedLevel + "'."
            );
        }

        // Règle 4 (409 Conflict) : impossible de créer un objectif déjà atteint sur ce niveau
        boolean alreadyAchieved = learnerExams.stream()
                .filter(e -> "COMPLETED".equalsIgnoreCase(e.getStatus()))
                .filter(e -> normalizedLevel.equalsIgnoreCase(e.getLevel()))
                .anyMatch(e -> e.getScore() != null && e.getScore() >= request.getTargetScore());

        if (alreadyAchieved) {
            throw new BusinessConflictException(
                    "L'apprenant '" + request.getLearnerId() + "' a déjà atteint un score >= "
                            + request.getTargetScore() + " au niveau " + normalizedLevel + "."
            );
        }

        String status = normalizeAndValidateStatus(request.getStatus(), "IN_PROGRESS");

        LearnerGoal goal = LearnerGoal.builder()
                .learnerId(request.getLearnerId().trim())
                .targetLevel(normalizedLevel)
                .targetScore(request.getTargetScore())
                .deadline(deadline)
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();

        return goalRepository.save(goal);
    }

    public List<LearnerGoal> getAllGoals(String learnerId, String status) {
        boolean hasLearner = learnerId != null && !learnerId.isBlank();
        boolean hasStatus = status != null && !status.isBlank();

        if (hasLearner && hasStatus) {
            return goalRepository.findByLearnerIdIgnoreCaseAndStatusIgnoreCase(learnerId, status);
        }
        if (hasLearner) {
            return goalRepository.findByLearnerIdIgnoreCase(learnerId);
        }
        if (hasStatus) {
            return goalRepository.findByStatusIgnoreCase(status);
        }
        return goalRepository.findAll();
    }

    public LearnerGoalDetailDTO getEnrichedGoalById(Long id) {
        LearnerGoal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Objectif introuvable avec id=" + id));

        // Enrichissement synchrone via OpenFeign (Exam Simulation)
        List<ExamHistoryDTO> exams = examSimulationClient.getLearnerExamHistory(goal.getLearnerId());
        if (exams == null) {
            exams = List.of();
        }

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

        double progressPct = 0.0;
        if (goal.getTargetScore() != null && goal.getTargetScore() > 0) {
            progressPct = Math.min(100.0, Math.round((averageScore / goal.getTargetScore()) * 1000.0) / 10.0);
        }

        return LearnerGoalDetailDTO.builder()
                .id(goal.getId())
                .learnerId(goal.getLearnerId())
                .targetLevel(goal.getTargetLevel())
                .targetScore(goal.getTargetScore())
                .deadline(goal.getDeadline())
                .status(goal.getStatus())
                .createdAt(goal.getCreatedAt())
                .totalExams(exams.size())
                .completedExams(completedExams)
                .currentAverageScore(averageScore)
                .progressPercentage(progressPct)
                .examHistory(exams)
                .build();
    }

    public LearnerGoal updateGoal(Long id, LearnerGoalRequest request) {
        LearnerGoal existing = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Objectif introuvable avec id=" + id));

        if (request.getTargetScore() != null) {
            validateScore(request.getTargetScore());
            existing.setTargetScore(request.getTargetScore());
        }
        if (request.getDeadline() != null) {
            if (request.getDeadline().isBefore(LocalDate.now())) {
                throw new BadRequestException("La date limite (deadline) ne peut pas être dans le passé.");
            }
            existing.setDeadline(request.getDeadline());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            existing.setStatus(normalizeAndValidateStatus(request.getStatus(), existing.getStatus()));
        }

        return goalRepository.save(existing);
    }

    public void deleteGoal(Long id) {
        LearnerGoal existing = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Objectif introuvable avec id=" + id));
        goalRepository.delete(existing);
    }

    private String normalizeAndValidateLevel(String level) {
        if (level == null || level.isBlank()) {
            throw new BadRequestException("Le niveau CECRL cible est obligatoire (B1, B2, C1 ou C2).");
        }
        String normalized = level.trim().toUpperCase();
        if (!VALID_LEVELS.contains(normalized)) {
            throw new BadRequestException("Niveau CECRL invalide : '" + level + "'. Valeurs autorisées : B1, B2, C1, C2.");
        }
        return normalized;
    }

    private void validateScore(Double score) {
        if (score == null || score < 0.0 || score > 100.0) {
            throw new BadRequestException("Le score cible (targetScore) doit être compris entre 0 et 100.");
        }
    }

    private String normalizeAndValidateStatus(String status, String defaultStatus) {
        if (status == null || status.isBlank()) {
            return defaultStatus;
        }
        String normalized = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new BadRequestException("Statut invalide : '" + status + "'. Valeurs autorisées : IN_PROGRESS, ACHIEVED, EXPIRED.");
        }
        return normalized;
    }
}
