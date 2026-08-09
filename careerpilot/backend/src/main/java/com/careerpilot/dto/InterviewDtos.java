package com.careerpilot.dto;

import com.careerpilot.entity.InterviewStatus;
import com.careerpilot.entity.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public class InterviewDtos {
    public record GenerateInterviewRequest(@NotNull Long jobId) {}
    public record AnswerRequest(@NotBlank String answer) {}
    public record QuestionResponse(Long id, String question, QuestionType questionType, String answer, Double score,
                                   List<String> strengths, List<String> weaknesses, String feedback, String idealAnswer) {}
    public record InterviewResponse(Long id, Long jobId, String company, String jobTitle, InterviewStatus status,
                                    Double totalScore, Instant createdAt, Instant completedAt,
                                    List<QuestionResponse> questions) {}
    public record ReportResponse(Double overallScore, Double technicalScore, Double codingScore, Double hrScore,
                                 List<String> strengths, List<String> weaknesses, List<String> recommendedTopics,
                                 List<QuestionResponse> questions) {}
}
