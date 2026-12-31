package tn.esprit.progress_dashboard.client;

import tn.esprit.progress_dashboard.dto.OralSessionHistoryDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "oral-practice")
public interface OralPracticeClient {

    @GetMapping("/oral/api/sessions/history/{userId}")
    List<OralSessionHistoryDTO> getUserHistory(
            @PathVariable("userId") String userId
    );
}