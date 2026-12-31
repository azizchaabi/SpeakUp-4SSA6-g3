package tn.esprit.progress_dashboard.controllers;

import tn.esprit.progress_dashboard.client.OralPracticeClient;
import tn.esprit.progress_dashboard.dto.OralSessionHistoryDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/oral-history")
public class OralHistoryController {

    private final OralPracticeClient oralPracticeClient;

    public OralHistoryController(OralPracticeClient oralPracticeClient) {
        this.oralPracticeClient = oralPracticeClient;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<OralSessionHistoryDTO>> getUserHistory(
            @PathVariable String userId) {

        List<OralSessionHistoryDTO> history =
                oralPracticeClient.getUserHistory(userId);

        return ResponseEntity.ok(history);
    }
}