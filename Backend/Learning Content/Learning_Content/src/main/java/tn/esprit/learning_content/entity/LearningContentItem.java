package tn.esprit.learning_content.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "learning_contents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningContentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content_code", nullable = false, unique = true, length = 100)
    private String contentCode;

    @Column(name = "content_type", nullable = false, length = 30)
    private String contentType;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, length = 10)
    private String language;

    @Column(name = "cecr_level", nullable = false, length = 10)
    private String cecrLevel;

    @Column(name = "author_id", nullable = false, length = 100)
    private String authorId;

    @Column(nullable = false)
    private Boolean published;

    @Column(name = "published_at", nullable = false)
    private LocalDateTime publishedAt;
}
