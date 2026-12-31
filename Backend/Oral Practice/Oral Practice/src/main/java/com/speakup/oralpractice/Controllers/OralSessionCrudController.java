package com.speakup.oralpractice.Controllers;

import com.speakup.oralpractice.entity.OralSession;
import com.speakup.oralpractice.service.OralSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/oral/api/sessions")
@Tag(name = "Oral Sessions", description = "CRUD des sessions orales")
@ApiResponse(responseCode = "401", description = "Jeton absent ou invalide (Gateway)", content = @Content)
public class OralSessionCrudController {

    private final OralSessionService oralSessionService;

    public OralSessionCrudController(OralSessionService oralSessionService) {
        this.oralSessionService = oralSessionService;
    }

    @Operation(summary = "Lister toutes les sessions")
    @ApiResponse(responseCode = "200", description = "Liste des sessions")
    @GetMapping
    public List<OralSession> getAll() {
        return oralSessionService.getAll();
    }

    @Operation(summary = "Recuperer une session par id")
    @ApiResponse(responseCode = "200", description = "Session trouvée")
    @ApiResponse(responseCode = "404", description = "Session introuvable", content = @Content)
    @GetMapping("/{id}")
    public OralSession getById(@PathVariable String id) {
        return oralSessionService.getById(id);
    }

    @Operation(summary = "Creer une session")
    @ApiResponse(responseCode = "201", description = "Session créée")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    @ApiResponse(responseCode = "409", description = "La session existe déjà", content = @Content)
    @PostMapping
    public ResponseEntity<OralSession> create(@Valid @RequestBody OralSession session) {
        return ResponseEntity.status(HttpStatus.CREATED).body(oralSessionService.create(session));
    }

    @Operation(summary = "Modifier une session")
    @ApiResponse(responseCode = "200", description = "Session modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    @ApiResponse(responseCode = "404", description = "Session introuvable", content = @Content)
    @PutMapping("/{id}")
    public OralSession update(@PathVariable String id, @Valid @RequestBody OralSession session) {
        return oralSessionService.update(id, session);
    }

    @Operation(summary = "Supprimer une session")
    @ApiResponse(responseCode = "204", description = "Session supprimée")
    @ApiResponse(responseCode = "404", description = "Session introuvable", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        oralSessionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
