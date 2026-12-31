package tn.esprit.progress_dashboard.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.progress_dashboard.dto.ExamHistoryDTO;

import java.util.List;

@FeignClient(name = "exam-simulation")
public interface ExamSimulationClient {

    @GetMapping("/api/exams/history")
    List<ExamHistoryDTO> getAllExamHistory();

    @GetMapping("/api/exams/history/{learnerId}")
    List<ExamHistoryDTO> getLearnerExamHistory(@PathVariable("learnerId") String learnerId);
}
