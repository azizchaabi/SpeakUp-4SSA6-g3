package com.speakup.oralpractice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "oral_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OralSession {

    @Id
    @Column(name = "session_id")
    private String sessionId;

    @NotBlank(message = "userId est obligatoire")
    @Column(nullable = false)
    private String userId;

    @Pattern(regexp = "(?i)fr|en", message = "La langue doit être fr ou en")
    private String language;

    @Min(value = 0, message = "Le score doit être entre 0 et 100")
    @Max(value = 100, message = "Le score doit être entre 0 et 100")
    private Double pronunciationScore;

    @Min(value = 0, message = "Le score doit être entre 0 et 100")
    @Max(value = 100, message = "Le score doit être entre 0 et 100")
    private Double fluencyScore;

    @Min(value = 0, message = "Le score doit être entre 0 et 100")
    @Max(value = 100, message = "Le score doit être entre 0 et 100")
    private Double intonationScore;

    @Min(value = 0, message = "Le score doit être entre 0 et 100")
    @Max(value = 100, message = "Le score doit être entre 0 et 100")
    private Double overallScore;

    @Size(max = 255, message = "Le feedback ne doit pas dépasser 255 caractères")
    private String feedback;

    private Boolean isSimulated;

    private LocalDateTime completedAt;
}