package tn.esprit.evaluation_feedback.Controllers;

import tn.esprit.evaluation_feedback.dto.EvaluationDetails;
import tn.esprit.evaluation_feedback.dto.EvaluationRequest;
import tn.esprit.evaluation_feedback.dto.EvaluationResponse;
import tn.esprit.evaluation_feedback.service.EvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {
    private final EvaluationService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationResponse create(@Valid @RequestBody EvaluationRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<EvaluationResponse> findAll(@RequestParam(name = "learnerId", required = false) String learnerId) {
        return service.findAll(learnerId);
    }

    @GetMapping("/{id}")
    public EvaluationResponse findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/details")
    public EvaluationDetails details(@PathVariable("id") Long id) {
        return service.details(id);
    }

    @PutMapping("/{id}")
    public EvaluationResponse update(@PathVariable("id") Long id, @Valid @RequestBody EvaluationRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/validate")
    public EvaluationResponse validate(@PathVariable("id") Long id) {
        return service.validate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}
