package tn.esprit.evaluation_feedback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.evaluation_feedback.entity.Feedback;
import tn.esprit.evaluation_feedback.repository.FeedbackRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
@Tag(name = "Feedback", description = "CRUD des evaluations et feedbacks")
public class FeedbackController {

    private final FeedbackRepository repository;

    public FeedbackController(FeedbackRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Lister les feedbacks (filtre optionnel par userId)")
    @GetMapping
    public List<Feedback> getAll(@RequestParam(required = false) String userId) {
        if (userId != null && !userId.isBlank()) {
            return repository.findByUserIdOrderByCreatedAtDesc(userId);
        }
        return repository.findAll();
    }

    @Operation(summary = "Recuperer un feedback par id")
    @GetMapping("/{id}")
    public Feedback getById(@PathVariable Long id) {
        return find(id);
    }

    @Operation(summary = "Creer un feedback")
    @PostMapping
    public ResponseEntity<Feedback> create(@Valid @RequestBody Feedback feedback) {
        feedback.setId(null);
        feedback.setCreatedAt(LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(feedback));
    }

    @Operation(summary = "Modifier un feedback")
    @PutMapping("/{id}")
    public Feedback update(@PathVariable Long id, @Valid @RequestBody Feedback feedback) {
        Feedback existing = find(id);
        existing.setUserId(feedback.getUserId());
        existing.setSessionId(feedback.getSessionId());
        existing.setEvaluationType(feedback.getEvaluationType());
        existing.setScore(feedback.getScore());
        existing.setComment(feedback.getComment());
        return repository.save(existing);
    }

    @Operation(summary = "Supprimer un feedback")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(find(id));
        return ResponseEntity.noContent().build();
    }

    private Feedback find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Feedback " + id + " introuvable"));
    }
}
