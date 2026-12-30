package tn.esprit.learning_content.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.learning_content.dto.ContenuRequest;
import tn.esprit.learning_content.dto.CoursRequest;
import tn.esprit.learning_content.dto.ExerciceRequest;
import tn.esprit.learning_content.dto.LeconRequest;
import tn.esprit.learning_content.entity.Contenu;
import tn.esprit.learning_content.entity.Cours;
import tn.esprit.learning_content.entity.Exercice;
import tn.esprit.learning_content.entity.Langue;
import tn.esprit.learning_content.entity.Lecon;
import tn.esprit.learning_content.entity.NiveauCECRL;
import tn.esprit.learning_content.service.CoursService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/cours")
@CrossOrigin(origins = "*")
@Tag(name = "Cours, Leçons, Contenus & Exercices", description = "Modèle complet conforme au diagramme de classes Learning Content (Cours → Leçon → Contenu / Exercice QCM & Oral)")
public class CoursController {

    private final CoursService coursService;

    public CoursController(CoursService coursService) {
        this.coursService = coursService;
    }

    @PostMapping
    @Operation(summary = "Créer un cours")
    public ResponseEntity<Cours> creerCours(@Valid @RequestBody CoursRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(coursService.creerCours(request));
    }

    @GetMapping
    @Operation(summary = "Lister les cours", description = "Filtres optionnels par niveau CECRL, langue ou statut de publication.")
    public ResponseEntity<List<Cours>> listerCours(
            @RequestParam(required = false) NiveauCECRL niveau,
            @RequestParam(required = false) Langue langue,
            @RequestParam(required = false) Boolean estPublie
    ) {
        return ResponseEntity.ok(coursService.listerCours(niveau, langue, estPublie));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un cours avec ses leçons et contenus")
    public ResponseEntity<Cours> getCoursById(@PathVariable UUID id) {
        return ResponseEntity.ok(coursService.getCoursById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un cours")
    public ResponseEntity<Cours> modifierCours(@PathVariable UUID id, @Valid @RequestBody CoursRequest request) {
        return ResponseEntity.ok(coursService.modifierCours(id, request));
    }

    @PatchMapping("/{id}/publier")
    @Operation(summary = "Publier un cours et notifier via RabbitMQ", description = "Passe estPublie=true en MySQL et émet COURSE_PUBLISHED sur speakup.events.")
    public ResponseEntity<Cours> publierCours(@PathVariable UUID id) {
        return ResponseEntity.ok(coursService.publierCours(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un cours (cascade sur ses leçons et contenus)")
    public ResponseEntity<Void> supprimerCours(@PathVariable UUID id) {
        coursService.supprimerCours(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{coursId}/lecons")
    @Operation(summary = "Ajouter une leçon à un cours")
    public ResponseEntity<Lecon> ajouterLecon(@PathVariable UUID coursId, @Valid @RequestBody LeconRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(coursService.ajouterLecon(coursId, request));
    }

    @GetMapping("/{coursId}/lecons")
    @Operation(summary = "Lister les leçons d'un cours")
    public ResponseEntity<List<Lecon>> listerLecons(@PathVariable UUID coursId) {
        return ResponseEntity.ok(coursService.listerLecons(coursId));
    }

    @DeleteMapping("/{coursId}/lecons/{leconId}")
    @Operation(summary = "Supprimer une leçon d'un cours")
    public ResponseEntity<Void> supprimerLecon(@PathVariable UUID coursId, @PathVariable UUID leconId) {
        coursService.supprimerLecon(coursId, leconId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/lecons/{leconId}/contenus")
    @Operation(summary = "Ajouter un contenu (VIDEO, AUDIO, TEXTE, PDF, QUIZ, EXAMEN) à une leçon")
    public ResponseEntity<Contenu> ajouterContenu(@PathVariable UUID leconId, @Valid @RequestBody ContenuRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(coursService.ajouterContenu(leconId, request));
    }

    @GetMapping("/lecons/{leconId}/contenus")
    @Operation(summary = "Lister les contenus d'une leçon")
    public ResponseEntity<List<Contenu>> listerContenus(@PathVariable UUID leconId) {
        return ResponseEntity.ok(coursService.listerContenus(leconId));
    }

    @PostMapping("/lecons/{leconId}/exercices")
    @Operation(summary = "Ajouter un exercice (QCM, Oral, Vrai/Faux) à une leçon et notifier via RabbitMQ")
    public ResponseEntity<Exercice> ajouterExercice(@PathVariable UUID leconId, @Valid @RequestBody ExerciceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(coursService.ajouterExercice(leconId, request));
    }

    @PostMapping("/exercices/{exerciceId}/verifier")
    @Operation(summary = "Vérifier la réponse d'un apprenant à un exercice (QCM ou Oral)")
    public ResponseEntity<Map<String, Object>> verifierReponse(
            @PathVariable UUID exerciceId,
            @RequestParam String reponse
    ) {
        return ResponseEntity.ok(coursService.verifierReponseExercice(exerciceId, reponse));
    }
}
