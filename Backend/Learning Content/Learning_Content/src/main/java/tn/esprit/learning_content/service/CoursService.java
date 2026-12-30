package tn.esprit.learning_content.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.learning_content.dto.ContenuRequest;
import tn.esprit.learning_content.dto.CoursRequest;
import tn.esprit.learning_content.dto.ExerciceRequest;
import tn.esprit.learning_content.dto.LearningContentEvent;
import tn.esprit.learning_content.dto.LeconRequest;
import tn.esprit.learning_content.entity.Contenu;
import tn.esprit.learning_content.entity.Cours;
import tn.esprit.learning_content.entity.Exercice;
import tn.esprit.learning_content.entity.ExerciceChoixMultiple;
import tn.esprit.learning_content.entity.ExerciceOral;
import tn.esprit.learning_content.entity.Langue;
import tn.esprit.learning_content.entity.Lecon;
import tn.esprit.learning_content.entity.NiveauCECRL;
import tn.esprit.learning_content.entity.TypeContenu;
import tn.esprit.learning_content.entity.TypeExercice;
import tn.esprit.learning_content.exception.ResourceNotFoundException;
import tn.esprit.learning_content.messaging.LearningContentEventPublisher;
import tn.esprit.learning_content.repository.ContenuRepository;
import tn.esprit.learning_content.repository.CoursRepository;
import tn.esprit.learning_content.repository.ExerciceRepository;
import tn.esprit.learning_content.repository.LeconRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CoursService {

    private final CoursRepository coursRepository;
    private final LeconRepository leconRepository;
    private final ContenuRepository contenuRepository;
    private final ExerciceRepository exerciceRepository;
    private final LearningContentEventPublisher eventPublisher;

    public CoursService(
            CoursRepository coursRepository,
            LeconRepository leconRepository,
            ContenuRepository contenuRepository,
            ExerciceRepository exerciceRepository,
            LearningContentEventPublisher eventPublisher
    ) {
        this.coursRepository = coursRepository;
        this.leconRepository = leconRepository;
        this.contenuRepository = contenuRepository;
        this.exerciceRepository = exerciceRepository;
        this.eventPublisher = eventPublisher;
    }

    public Cours creerCours(CoursRequest request) {
        Cours cours = new Cours();
        cours.setTitre(request.getTitre());
        cours.setDescription(request.getDescription());
        cours.setNiveauCECRL(request.getNiveauCECRL());
        cours.setLangue(request.getLangue());
        cours.setDuree(request.getDuree());
        cours.setEstPublie(Boolean.TRUE.equals(request.getEstPublie()));
        cours.setAuthorId(request.getAuthorId() != null && !request.getAuthorId().isBlank()
                ? request.getAuthorId()
                : "trainer-01");

        Cours saved = coursRepository.save(cours);
        if (Boolean.TRUE.equals(saved.getEstPublie())) {
            publierEvenementCours(saved);
        }
        return saved;
    }

    public List<Cours> listerCours(NiveauCECRL niveau, Langue langue, Boolean estPublie) {
        if (niveau != null) {
            return coursRepository.findByNiveauCECRL(niveau);
        }
        if (langue != null) {
            return coursRepository.findByLangue(langue);
        }
        if (estPublie != null) {
            return coursRepository.findByEstPublie(estPublie);
        }
        return coursRepository.findAll();
    }

    public Cours getCoursById(UUID id) {
        return coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours introuvable avec id=" + id));
    }

    public Cours modifierCours(UUID id, CoursRequest request) {
        Cours existing = getCoursById(id);
        existing.setTitre(request.getTitre());
        existing.setDescription(request.getDescription());
        existing.setNiveauCECRL(request.getNiveauCECRL());
        existing.setLangue(request.getLangue());
        existing.setDuree(request.getDuree());
        if (request.getEstPublie() != null) {
            existing.setEstPublie(request.getEstPublie());
        }
        return coursRepository.save(existing);
    }

    public Cours publierCours(UUID id) {
        Cours cours = getCoursById(id);
        cours.setEstPublie(true);
        Cours saved = coursRepository.save(cours);
        publierEvenementCours(saved);
        return saved;
    }

    public void supprimerCours(UUID id) {
        Cours cours = getCoursById(id);
        coursRepository.delete(cours);
    }

    @Transactional
    public Lecon ajouterLecon(UUID coursId, LeconRequest request) {
        Cours cours = getCoursById(coursId);
        Lecon lecon = new Lecon();
        lecon.setTitre(request.getTitre());
        lecon.setOrdre(request.getOrdre());
        lecon.setDescription(request.getDescription());
        cours.ajouterLecon(lecon);
        return leconRepository.save(lecon);
    }

    public List<Lecon> listerLecons(UUID coursId) {
        getCoursById(coursId);
        return leconRepository.findByCoursIdOrderByOrdreAsc(coursId);
    }

    @Transactional
    public void supprimerLecon(UUID coursId, UUID leconId) {
        Cours cours = getCoursById(coursId);
        boolean removed = cours.supprimerLecon(leconId);
        if (!removed) {
            throw new ResourceNotFoundException("Leçon introuvable avec id=" + leconId + " dans le cours " + coursId);
        }
        coursRepository.save(cours);
    }

    @Transactional
    public Contenu ajouterContenu(UUID leconId, ContenuRequest request) {
        Lecon lecon = leconRepository.findById(leconId)
                .orElseThrow(() -> new ResourceNotFoundException("Leçon introuvable avec id=" + leconId));

        Contenu contenu = new Contenu();
        contenu.setTitre(request.getTitre());
        contenu.setType(request.getType());
        contenu.setUrl(request.getUrl());
        contenu.setDuree(request.getDuree());
        contenu.setOrdre(request.getOrdre());
        lecon.ajouterContenu(contenu);
        return contenuRepository.save(contenu);
    }

    public List<Contenu> listerContenus(UUID leconId) {
        if (!leconRepository.existsById(leconId)) {
            throw new ResourceNotFoundException("Leçon introuvable avec id=" + leconId);
        }
        return contenuRepository.findByLeconIdOrderByOrdreAsc(leconId);
    }

    @Transactional
    public Exercice ajouterExercice(UUID leconId, ExerciceRequest request) {
        Lecon lecon = leconRepository.findById(leconId)
                .orElseThrow(() -> new ResourceNotFoundException("Leçon introuvable avec id=" + leconId));

        Exercice exercice;
        if (request.getTypeExercice() == TypeExercice.CHOIX_MULTIPLE) {
            if (request.getOptions() == null || request.getOptions().size() < 2) {
                throw new IllegalArgumentException("Un exercice à choix multiple nécessite au moins 2 options.");
            }
            if (request.getIndiceBonneReponse() == null
                    || request.getIndiceBonneReponse() < 0
                    || request.getIndiceBonneReponse() >= request.getOptions().size()) {
                throw new IllegalArgumentException("indiceBonneReponse est invalide par rapport au nombre d'options.");
            }
            ExerciceChoixMultiple qcm = new ExerciceChoixMultiple();
            qcm.setOptions(new ArrayList<>(request.getOptions()));
            qcm.setIndiceBonneReponse(request.getIndiceBonneReponse());
            exercice = qcm;
        } else if (request.getTypeExercice() == TypeExercice.EXPRESSION_ORALE) {
            if (request.getTexteAttendu() == null || request.getTexteAttendu().isBlank()) {
                throw new IllegalArgumentException("texteAttendu est obligatoire pour un ExerciceOral.");
            }
            ExerciceOral oral = new ExerciceOral();
            oral.setTexteAttendu(request.getTexteAttendu());
            oral.setTolerance(request.getTolerance() != null ? request.getTolerance() : 0.75);
            exercice = oral;
        } else {
            exercice = new Exercice();
        }

        exercice.setTitre(request.getTitre());
        exercice.setType(TypeContenu.EXERCICE);
        exercice.setUrl(request.getUrl());
        exercice.setDuree(request.getDuree());
        exercice.setOrdre(request.getOrdre());
        exercice.setQuestion(request.getQuestion());
        exercice.setTypeExercice(request.getTypeExercice());
        exercice.setPoints(request.getPoints());
        lecon.ajouterContenu(exercice);

        Exercice saved = exerciceRepository.save(exercice);
        publierEvenementExercice(saved, lecon.getCours());
        return saved;
    }

    public Map<String, Object> verifierReponseExercice(UUID exerciceId, String reponse) {
        Exercice exercice = exerciceRepository.findById(exerciceId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercice introuvable avec id=" + exerciceId));

        boolean correct = exercice.verifierReponse(reponse);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("exerciceId", exercice.getId());
        result.put("typeExercice", exercice.getTypeExercice());
        result.put("correct", correct);
        result.put("pointsObtenus", correct ? exercice.getPoints() : 0);
        if (exercice instanceof ExerciceOral oral) {
            result.put("scoreSimilarite", oral.evaluer(reponse));
        }
        return result;
    }

    private void publierEvenementCours(Cours cours) {
        LearningContentEvent event = LearningContentEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("COURSE_PUBLISHED")
                .contentId(cours.getId() != null ? cours.getId().toString() : UUID.randomUUID().toString())
                .contentType("COURSE")
                .title(cours.getTitre())
                .description(cours.getDescription())
                .language(cours.getLangue().name())
                .cecrLevel(cours.getNiveauCECRL().name())
                .authorId(cours.getAuthorId())
                .message(String.format("Nouveau cours publié (%s - %s) : %s",
                        cours.getLangue().name(), cours.getNiveauCECRL().name(), cours.getTitre()))
                .timestamp(Instant.now().toString())
                .build();
        eventPublisher.publishCourseEvent(event);
    }

    private void publierEvenementExercice(Exercice exercice, Cours cours) {
        String lang = cours != null && cours.getLangue() != null ? cours.getLangue().name() : "FR";
        String level = cours != null && cours.getNiveauCECRL() != null ? cours.getNiveauCECRL().name() : "B1";
        String author = cours != null && cours.getAuthorId() != null ? cours.getAuthorId() : "trainer-01";

        LearningContentEvent event = LearningContentEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("EXERCISE_PUBLISHED")
                .contentId(exercice.getId() != null ? exercice.getId().toString() : UUID.randomUUID().toString())
                .contentType("EXERCISE")
                .title(exercice.getTitre())
                .description(exercice.getQuestion())
                .language(lang)
                .cecrLevel(level)
                .authorId(author)
                .message(String.format("Nouvel exercice publié (%s - %s) : %s", lang, level, exercice.getTitre()))
                .timestamp(Instant.now().toString())
                .build();
        eventPublisher.publishExerciseEvent(event);
    }
}
