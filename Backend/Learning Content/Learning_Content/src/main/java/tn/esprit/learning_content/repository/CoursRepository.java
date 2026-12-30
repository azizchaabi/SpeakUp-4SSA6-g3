package tn.esprit.learning_content.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.learning_content.entity.Cours;
import tn.esprit.learning_content.entity.Langue;
import tn.esprit.learning_content.entity.NiveauCECRL;

import java.util.List;
import java.util.UUID;

public interface CoursRepository extends JpaRepository<Cours, UUID> {
    List<Cours> findByNiveauCECRL(NiveauCECRL niveauCECRL);
    List<Cours> findByLangue(Langue langue);
    List<Cours> findByEstPublie(Boolean estPublie);
}
