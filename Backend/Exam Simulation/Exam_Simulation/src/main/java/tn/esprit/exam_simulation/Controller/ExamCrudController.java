package tn.esprit.exam_simulation.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.exam_simulation.Entity.Exam;
import tn.esprit.exam_simulation.Repository.ExamRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
@Tag(name = "Exams", description = "CRUD des examens")
public class ExamCrudController {

    private final ExamRepository repository;

    public ExamCrudController(ExamRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Lister les examens")
    @GetMapping
    public List<Exam> getAll() {
        return repository.findAll();
    }

    @Operation(summary = "Recuperer un examen par id")
    @GetMapping("/{id:\\d+}")
    public Exam getById(@PathVariable Long id) {
        return find(id);
    }

    @Operation(summary = "Creer un examen")
    @PostMapping
    public ResponseEntity<Exam> create(@RequestBody Exam exam) {
        if (exam.getTitle() == null || exam.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title est obligatoire");
        }
        exam.setId(null);
        exam.setCreatedAt(LocalDateTime.now());
        if (exam.getStatus() == null) {
            exam.setStatus("DRAFT");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(exam));
    }

    @Operation(summary = "Modifier un examen")
    @PutMapping("/{id:\\d+}")
    public Exam update(@PathVariable Long id, @RequestBody Exam exam) {
        Exam existing = find(id);
        if (exam.getTitle() != null && !exam.getTitle().isBlank()) {
            existing.setTitle(exam.getTitle());
        }
        existing.setLanguage(exam.getLanguage());
        existing.setLevel(exam.getLevel());
        existing.setDurationMinutes(exam.getDurationMinutes());
        if (exam.getStatus() != null) {
            existing.setStatus(exam.getStatus());
        }
        return repository.save(existing);
    }

    @Operation(summary = "Supprimer un examen")
    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(find(id));
        return ResponseEntity.noContent().build();
    }

    private Exam find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Examen " + id + " introuvable"));
    }
}
