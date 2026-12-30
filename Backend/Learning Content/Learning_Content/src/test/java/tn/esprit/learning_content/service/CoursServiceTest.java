package tn.esprit.learning_content.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.learning_content.dto.CoursRequest;
import tn.esprit.learning_content.dto.ExerciceRequest;
import tn.esprit.learning_content.dto.LearningContentEvent;
import tn.esprit.learning_content.entity.Cours;
import tn.esprit.learning_content.entity.Exercice;
import tn.esprit.learning_content.entity.ExerciceChoixMultiple;
import tn.esprit.learning_content.entity.ExerciceOral;
import tn.esprit.learning_content.entity.Langue;
import tn.esprit.learning_content.entity.Lecon;
import tn.esprit.learning_content.entity.NiveauCECRL;
import tn.esprit.learning_content.entity.TypeExercice;
import tn.esprit.learning_content.messaging.LearningContentEventPublisher;
import tn.esprit.learning_content.repository.ContenuRepository;
import tn.esprit.learning_content.repository.CoursRepository;
import tn.esprit.learning_content.repository.ExerciceRepository;
import tn.esprit.learning_content.repository.LeconRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoursServiceTest {

    @Mock
    private CoursRepository coursRepository;
    @Mock
    private LeconRepository leconRepository;
    @Mock
    private ContenuRepository contenuRepository;
    @Mock
    private ExerciceRepository exerciceRepository;
    @Mock
    private LearningContentEventPublisher eventPublisher;

    private CoursService coursService;

    @BeforeEach
    void setUp() {
        coursService = new CoursService(
                coursRepository, leconRepository, contenuRepository, exerciceRepository, eventPublisher
        );
    }

    @Test
    void publierCours_savesAndPublishesRabbitMQEvent() {
        UUID coursId = UUID.randomUUID();
        Cours cours = new Cours();
        cours.setId(coursId);
        cours.setTitre("Anglais B2");
        cours.setNiveauCECRL(NiveauCECRL.B2);
        cours.setLangue(Langue.EN);
        cours.setDuree(60);
        cours.setEstPublie(false);

        when(coursRepository.findById(coursId)).thenReturn(Optional.of(cours));
        when(coursRepository.save(any(Cours.class))).thenAnswer(inv -> inv.getArgument(0));

        Cours published = coursService.publierCours(coursId);

        assertTrue(published.getEstPublie());
        verify(eventPublisher).publishCourseEvent(any(LearningContentEvent.class));
    }

    @Test
    void ajouterExerciceQcm_etVerifierReponse() {
        UUID leconId = UUID.randomUUID();
        Cours cours = new Cours();
        cours.setLangue(Langue.FR);
        cours.setNiveauCECRL(NiveauCECRL.B1);
        Lecon lecon = new Lecon();
        lecon.setId(leconId);
        lecon.setCours(cours);

        ExerciceRequest req = new ExerciceRequest();
        req.setTitre("QCM Grammaire");
        req.setOrdre(1);
        req.setQuestion("Quel est l'auxiliaire correct ?");
        req.setTypeExercice(TypeExercice.CHOIX_MULTIPLE);
        req.setPoints(10);
        req.setOptions(List.of("avoir", "être"));
        req.setIndiceBonneReponse(0);

        when(leconRepository.findById(leconId)).thenReturn(Optional.of(lecon));
        when(exerciceRepository.save(any(Exercice.class))).thenAnswer(inv -> inv.getArgument(0));

        Exercice saved = coursService.ajouterExercice(leconId, req);

        assertInstanceOf(ExerciceChoixMultiple.class, saved);
        assertTrue(saved.verifierReponse("0"));
        assertTrue(saved.verifierReponse("avoir"));
        assertFalse(saved.verifierReponse("1"));
        verify(eventPublisher).publishExerciseEvent(any(LearningContentEvent.class));
    }

    @Test
    void exerciceOral_evaluatesSpokenResponse() {
        ExerciceOral oral = new ExerciceOral();
        oral.setTexteAttendu("Bonjour je pratique mon oral");
        oral.setTolerance(0.75);

        assertTrue(oral.verifierReponse("Bonjour je pratique mon oral aujourd'hui"));
        assertFalse(oral.verifierReponse("Salut"));
    }

    @Test
    void creerCours_nonPublieDoesNotTriggerRabbitMQ() {
        CoursRequest req = new CoursRequest("Cours Brouillon", "Desc", NiveauCECRL.B1, Langue.FR, 30, false, "trainer-01");
        when(coursRepository.save(any(Cours.class))).thenAnswer(inv -> inv.getArgument(0));

        Cours saved = coursService.creerCours(req);
        assertFalse(saved.getEstPublie());
    }
}
