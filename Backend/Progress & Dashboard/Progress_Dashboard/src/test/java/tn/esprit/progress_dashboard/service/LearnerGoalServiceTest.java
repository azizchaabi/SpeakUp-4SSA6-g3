package tn.esprit.progress_dashboard.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.progress_dashboard.client.ExamSimulationClient;
import tn.esprit.progress_dashboard.dto.ExamHistoryDTO;
import tn.esprit.progress_dashboard.dto.LearnerGoalDetailDTO;
import tn.esprit.progress_dashboard.dto.LearnerGoalRequest;
import tn.esprit.progress_dashboard.entity.LearnerGoal;
import tn.esprit.progress_dashboard.exception.BadRequestException;
import tn.esprit.progress_dashboard.exception.BusinessConflictException;
import tn.esprit.progress_dashboard.exception.ResourceNotFoundException;
import tn.esprit.progress_dashboard.repository.LearnerGoalRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearnerGoalServiceTest {

    @Mock
    private LearnerGoalRepository goalRepository;

    @Mock
    private ExamSimulationClient examSimulationClient;

    private LearnerGoalService service;

    @BeforeEach
    void setUp() {
        service = new LearnerGoalService(goalRepository, examSimulationClient);
    }

    @Test
    void createGoal_succeedsWhenRulesPass() {
        LearnerGoalRequest request = new LearnerGoalRequest(
                "learner-01",
                "C1",
                85.0,
                LocalDate.now().plusDays(30),
                "IN_PROGRESS"
        );

        ExamHistoryDTO exam = new ExamHistoryDTO(
                "exam-001", "learner-01", "DELF B2", "B2", "FR", "COMPLETED", 80.0, 15, "Bien", LocalDateTime.now()
        );
        when(examSimulationClient.getLearnerExamHistory("learner-01")).thenReturn(List.of(exam));
        when(goalRepository.existsByLearnerIdIgnoreCaseAndTargetLevelIgnoreCase("learner-01", "C1")).thenReturn(false);
        when(goalRepository.save(any(LearnerGoal.class))).thenAnswer(inv -> {
            LearnerGoal g = inv.getArgument(0);
            g.setId(1L);
            return g;
        });

        LearnerGoal created = service.createGoal(request);
        assertEquals(1L, created.getId());
        assertEquals("C1", created.getTargetLevel());
        assertEquals("IN_PROGRESS", created.getStatus());
    }

    @Test
    void createGoal_throws400WhenDeadlineIsInThePast() {
        LearnerGoalRequest request = new LearnerGoalRequest(
                "learner-01", "C1", 85.0, LocalDate.now().minusDays(1), "IN_PROGRESS"
        );
        assertThrows(BadRequestException.class, () -> service.createGoal(request));
    }

    @Test
    void createGoal_throws404WhenLearnerNotFoundInExamSimulation() {
        LearnerGoalRequest request = new LearnerGoalRequest(
                "unknown-learner", "C1", 85.0, LocalDate.now().plusDays(15), "IN_PROGRESS"
        );
        when(examSimulationClient.getLearnerExamHistory("unknown-learner")).thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class, () -> service.createGoal(request));
    }

    @Test
    void createGoal_throws409WhenDuplicateGoalForSameLevel() {
        LearnerGoalRequest request = new LearnerGoalRequest(
                "learner-01", "C1", 85.0, LocalDate.now().plusDays(15), "IN_PROGRESS"
        );
        ExamHistoryDTO exam = new ExamHistoryDTO(
                "exam-001", "learner-01", "DELF B2", "B2", "FR", "COMPLETED", 80.0, 15, "Bien", LocalDateTime.now()
        );
        when(examSimulationClient.getLearnerExamHistory("learner-01")).thenReturn(List.of(exam));
        when(goalRepository.existsByLearnerIdIgnoreCaseAndTargetLevelIgnoreCase("learner-01", "C1")).thenReturn(true);

        assertThrows(BusinessConflictException.class, () -> service.createGoal(request));
    }

    @Test
    void createGoal_throws409WhenTargetAlreadyAchievedOnLevel() {
        LearnerGoalRequest request = new LearnerGoalRequest(
                "learner-01", "B2", 80.0, LocalDate.now().plusDays(15), "IN_PROGRESS"
        );
        ExamHistoryDTO exam = new ExamHistoryDTO(
                "exam-001", "learner-01", "DELF B2", "B2", "FR", "COMPLETED", 84.5, 15, "Bien", LocalDateTime.now()
        );
        when(examSimulationClient.getLearnerExamHistory("learner-01")).thenReturn(List.of(exam));
        when(goalRepository.existsByLearnerIdIgnoreCaseAndTargetLevelIgnoreCase("learner-01", "B2")).thenReturn(false);

        assertThrows(BusinessConflictException.class, () -> service.createGoal(request));
    }

    @Test
    void getEnrichedGoalById_computesProgressFromExamSimulation() {
        LearnerGoal goal = LearnerGoal.builder()
                .id(1L)
                .learnerId("learner-01")
                .targetLevel("C1")
                .targetScore(90.0)
                .deadline(LocalDate.now().plusDays(30))
                .status("IN_PROGRESS")
                .createdAt(LocalDateTime.now())
                .build();

        List<ExamHistoryDTO> exams = List.of(
                new ExamHistoryDTO("e1", "learner-01", "B2", "B2", "FR", "COMPLETED", 84.0, 15, "ok", LocalDateTime.now()),
                new ExamHistoryDTO("e2", "learner-01", "B2", "B2", "EN", "COMPLETED", 78.0, 20, "ok", LocalDateTime.now())
        );

        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));
        when(examSimulationClient.getLearnerExamHistory("learner-01")).thenReturn(exams);

        LearnerGoalDetailDTO detail = service.getEnrichedGoalById(1L);
        assertEquals(2, detail.getTotalExams());
        assertEquals(2, detail.getCompletedExams());
        assertEquals(81.0, detail.getCurrentAverageScore());
        assertEquals(90.0, detail.getProgressPercentage());
    }
}
