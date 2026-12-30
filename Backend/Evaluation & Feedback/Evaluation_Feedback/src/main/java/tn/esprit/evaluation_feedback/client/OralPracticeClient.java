package tn.esprit.evaluation_feedback.client;

import tn.esprit.evaluation_feedback.dto.OralSessionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "oral-practice", fallbackFactory = OralPracticeFallback.class)
public interface OralPracticeClient {

    @GetMapping("/oral/api/sessions/history/{userId}")
    List<OralSessionDto> history(@PathVariable("userId") String userId);
}
