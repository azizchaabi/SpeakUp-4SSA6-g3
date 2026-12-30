package tn.esprit.learning_content.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.learning_content.entity.LearningContentItem;

import java.util.List;
import java.util.Optional;

public interface LearningContentRepository extends JpaRepository<LearningContentItem, Long> {

    List<LearningContentItem> findByContentTypeIgnoreCase(String contentType);

    List<LearningContentItem> findByCecrLevelIgnoreCase(String cecrLevel);

    List<LearningContentItem> findByContentTypeIgnoreCaseAndCecrLevelIgnoreCase(String contentType, String cecrLevel);

    Optional<LearningContentItem> findByContentCode(String contentCode);
}
