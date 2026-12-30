package tn.esprit.learning_content.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.learning_content.entity.Exercice;

import java.util.List;
import java.util.UUID;

public interface ExerciceRepository extends JpaRepository<Exercice, UUID> {
    List<Exercice> findByLeconIdOrderByOrdreAsc(UUID leconId);
}
