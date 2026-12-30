package tn.esprit.evaluation_feedback.dto;

import java.util.List;

public record EvaluationDetails(EvaluationResponse evaluation, List<OralSessionDto> sessions) {}
