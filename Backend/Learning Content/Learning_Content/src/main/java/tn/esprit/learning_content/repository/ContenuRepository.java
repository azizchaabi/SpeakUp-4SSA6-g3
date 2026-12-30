package tn.esprit.learning_content.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.learning_content.entity.Contenu;

import java.util.List;
import java.util.UUID;

public interface ContenuRepository extends JpaRepository<Contenu, UUID> {
    List<Contenu> findByLeconIdOrderByOrdreAsc(UUID leconId);
}
