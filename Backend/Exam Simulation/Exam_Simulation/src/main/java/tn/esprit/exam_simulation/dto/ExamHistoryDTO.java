package tn.esprit.exam_simulation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public class ExamHistoryDTO {

    @Schema(description = "Identifiant unique de la simulation d'examen", example = "exam-001")
    private String examId;

    @Schema(description = "Identifiant de l'apprenant", example = "learner-01")
    private String learnerId;

    @Schema(description = "Titre de l'examen blanc", example = "Simulation Examen Oral CECRL B2")
    private String title;

    @Schema(description = "Niveau CECRL visé (B1, B2, C1, C2)", example = "B2")
    private String level;

    @Schema(description = "Langue de l'examen (FR ou EN)", example = "FR")
    private String language;

    @Schema(description = "Statut de la passation (COMPLETED, IN_PROGRESS, CANCELLED)", example = "COMPLETED")
    private String status;

    @Schema(description = "Note globale obtenue sur 100", example = "84.5")
    private Double score;

    @Schema(description = "Durée de l'épreuve en minutes", example = "15")
    private Integer durationMinutes;

    @Schema(description = "Commentaire de synthèse de l'examen", example = "Bonne maîtrise de l'argumentation orale et respect du temps imparti.")
    private String feedback;

    @Schema(description = "Date et heure de passation de l'examen")
    private LocalDateTime examDate;

    public ExamHistoryDTO() {
    }

    public ExamHistoryDTO(
            String examId,
            String learnerId,
            String title,
            String level,
            String language,
            String status,
            Double score,
            Integer durationMinutes,
            String feedback,
            LocalDateTime examDate
    ) {
        this.examId = examId;
        this.learnerId = learnerId;
        this.title = title;
        this.level = level;
        this.language = language;
        this.status = status;
        this.score = score;
        this.durationMinutes = durationMinutes;
        this.feedback = feedback;
        this.examDate = examDate;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getLearnerId() {
        return learnerId;
    }

    public void setLearnerId(String learnerId) {
        this.learnerId = learnerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public LocalDateTime getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDateTime examDate) {
        this.examDate = examDate;
    }
}
