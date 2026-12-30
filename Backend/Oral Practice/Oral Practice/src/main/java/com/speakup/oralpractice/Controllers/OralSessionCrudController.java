package com.speakup.oralpractice.Controllers;

import com.speakup.oralpractice.entity.OralSession;
import com.speakup.oralpractice.repository.OralSessionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/oral/api/sessions")
@Tag(name = "Oral Sessions", description = "CRUD des sessions orales")
public class OralSessionCrudController {

    private final OralSessionRepository repository;

    public OralSessionCrudController(OralSessionRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Lister toutes les sessions")
    @GetMapping
    public List<OralSession> getAll() {
        return repository.findAll();
    }

    @Operation(summary = "Recuperer une session par id")
    @GetMapping("/{id}")
    public OralSession getById(@PathVariable String id) {
        return find(id);
    }

    @Operation(summary = "Creer une session")
    @PostMapping
    public ResponseEntity<OralSession> create(@RequestBody OralSession session) {
        if (session.getUserId() == null || session.getUserId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId est obligatoire");
        }
        if (session.getSessionId() == null || session.getSessionId().isBlank()) {
            session.setSessionId("session-" + UUID.randomUUID());
        } else if (repository.existsById(session.getSessionId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La session existe deja");
        }
        if (session.getCompletedAt() == null) {
            session.setCompletedAt(LocalDateTime.now());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(session));
    }

    @Operation(summary = "Modifier une session")
    @PutMapping("/{id}")
    public OralSession update(@PathVariable String id, @RequestBody OralSession session) {
        OralSession existing = find(id);
        existing.setUserId(session.getUserId() != null ? session.getUserId() : existing.getUserId());
        existing.setLanguage(session.getLanguage());
        existing.setPronunciationScore(session.getPronunciationScore());
        existing.setFluencyScore(session.getFluencyScore());
        existing.setIntonationScore(session.getIntonationScore());
        existing.setOverallScore(session.getOverallScore());
        existing.setFeedback(session.getFeedback());
        existing.setIsSimulated(session.getIsSimulated());
        return repository.save(existing);
    }

    @Operation(summary = "Supprimer une session")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        repository.delete(find(id));
        return ResponseEntity.noContent().build();
    }

    private OralSession find(String id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Session " + id + " introuvable"));
    }
}
