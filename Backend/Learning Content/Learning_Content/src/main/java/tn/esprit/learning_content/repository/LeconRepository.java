package tn.esprit.learning_content.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.learning_content.entity.Lecon;

import java.util.List;
import java.util.UUID;

public interface LeconRepository extends JpaRepository<Lecon, UUID> {
    List<Lecon> findByCoursIdOrderByOrdreAsc(UUID coursId);
}
