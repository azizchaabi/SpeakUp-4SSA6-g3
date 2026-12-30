package tn.esprit.progress_dashboard.controllers;

import io.swagger.v3.oas.annotations.Operation;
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
import tn.esprit.progress_dashboard.dto.LearnerGoalDetailDTO;
import tn.esprit.progress_dashboard.dto.LearnerGoalRequest;
import tn.esprit.progress_dashboard.entity.LearnerGoal;
import tn.esprit.progress_dashboard.service.LearnerGoalService;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@CrossOrigin(origins = "*")
@Tag(name = "Learner Goals (CRUD + OpenFeign)", description = "Gestion des objectifs de progression avec règles métier et enrichissement synchrone depuis Exam Simulation")
public class LearnerGoalController {

    private final LearnerGoalService learnerGoalService;

    public LearnerGoalController(LearnerGoalService learnerGoalService) {
        this.learnerGoalService = learnerGoalService;
    }

    @GetMapping
    @Operation(summary = "Lister les objectifs", description = "Filtres optionnels par learnerId et status (IN_PROGRESS, ACHIEVED, EXPIRED).")
    public ResponseEntity<List<LearnerGoal>> getAllGoals(
            @RequestParam(required = false) String learnerId,
            @RequestParam(required = false) String status
    ) {
        return ResponseEntity.ok(learnerGoalService.getAllGoals(learnerId, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un objectif enrichi", description = "Retourne l'objectif sauvegardé enrichi en temps réel avec les examens de Exam Simulation (OpenFeign).")
    public ResponseEntity<LearnerGoalDetailDTO> getGoalById(@PathVariable Long id) {
        return ResponseEntity.ok(learnerGoalService.getEnrichedGoalById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un objectif de progression", description = "Applique les règles métier (400 date/niveau invalide, 404 apprenant inconnu dans Exam Simulation, 409 doublon ou déjà atteint, 503 service indisponible).")
    public ResponseEntity<LearnerGoal> createGoal(@Valid @RequestBody LearnerGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(learnerGoalService.createGoal(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un objectif existant", description = "Permet de mettre à jour targetScore, deadline ou status.")
    public ResponseEntity<LearnerGoal> updateGoal(
            @PathVariable Long id,
            @RequestBody LearnerGoalRequest request
    ) {
        return ResponseEntity.ok(learnerGoalService.updateGoal(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un objectif")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long id) {
        learnerGoalService.deleteGoal(id);
        return ResponseEntity.noContent().build();
    }
}
