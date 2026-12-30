package tn.esprit.learning_content.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.learning_content.dto.PublishContentRequest;
import tn.esprit.learning_content.dto.PublishContentResponse;
import tn.esprit.learning_content.entity.LearningContentItem;
import tn.esprit.learning_content.service.LearningContentService;

import java.util.List;

@RestController
@RequestMapping("/api/learning-content")
@CrossOrigin(origins = "*")
@Tag(name = "Learning Content", description = "Gestion MySQL et publication de cours, exercices et examens avec notification asynchrone RabbitMQ")
public class LearningContentController {

    private final LearningContentService learningContentService;

    public LearningContentController(LearningContentService learningContentService) {
        this.learningContentService = learningContentService;
    }

    @PostMapping("/courses/publish")
    @Operation(summary = "Créer et publier un nouveau cours", description = "Sauvegarde le cours dans MySQL puis envoie un événement asynchrone COURSE_PUBLISHED vers RabbitMQ.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cours sauvegardé en MySQL et événement COURSE_PUBLISHED envoyé"),
            @ApiResponse(responseCode = "400", description = "Données invalides (titre obligatoire manquant)")
    })
    public ResponseEntity<PublishContentResponse> publishCourse(@Valid @RequestBody PublishContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(learningContentService.publishCourse(request));
    }

    @PostMapping("/exercises/publish")
    @Operation(summary = "Créer et publier un nouvel exercice", description = "Sauvegarde l'exercice dans MySQL puis envoie un événement asynchrone EXERCISE_PUBLISHED vers RabbitMQ.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Exercice sauvegardé en MySQL et événement EXERCISE_PUBLISHED envoyé"),
            @ApiResponse(responseCode = "400", description = "Données invalides (titre obligatoire manquant)")
    })
    public ResponseEntity<PublishContentResponse> publishExercise(@Valid @RequestBody PublishContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(learningContentService.publishExercise(request));
    }

    @PostMapping("/exams/publish")
    @Operation(summary = "Créer et publier un nouvel examen", description = "Sauvegarde l'examen dans MySQL puis envoie un événement asynchrone EXAM_PUBLISHED vers RabbitMQ.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Examen sauvegardé en MySQL et événement EXAM_PUBLISHED envoyé"),
            @ApiResponse(responseCode = "400", description = "Données invalides (titre obligatoire manquant)")
    })
    public ResponseEntity<PublishContentResponse> publishExam(@Valid @RequestBody PublishContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(learningContentService.publishExam(request));
    }

    @GetMapping
    @Operation(summary = "Lister les contenus pédagogiques sauvegardés", description = "Filtres optionnels par contentType (COURSE, EXERCISE, EXAM) et cecrLevel (B1, B2, C1, C2).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des contenus pédagogiques retournée")
    })
    public ResponseEntity<List<LearningContentItem>> getAllContents(
            @RequestParam(required = false) String contentType,
            @RequestParam(required = false) String cecrLevel
    ) {
        return ResponseEntity.ok(learningContentService.getAllContents(contentType, cecrLevel));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un contenu pédagogique par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contenu pédagogique trouvé"),
            @ApiResponse(responseCode = "404", description = "Contenu pédagogique introuvable")
    })
    public ResponseEntity<LearningContentItem> getContentById(@PathVariable Long id) {
        return ResponseEntity.ok(learningContentService.getContentById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un contenu pédagogique existant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contenu pédagogique modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides (titre obligatoire manquant)"),
            @ApiResponse(responseCode = "404", description = "Contenu pédagogique introuvable")
    })
    public ResponseEntity<LearningContentItem> updateContent(
            @PathVariable Long id,
            @Valid @RequestBody PublishContentRequest request
    ) {
        return ResponseEntity.ok(learningContentService.updateContent(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un contenu pédagogique")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contenu pédagogique supprimé avec succès", content = @Content),
            @ApiResponse(responseCode = "404", description = "Contenu pédagogique introuvable")
    })
    public ResponseEntity<Void> deleteContent(@PathVariable Long id) {
        learningContentService.deleteContent(id);
        return ResponseEntity.noContent().build();
    }
}
