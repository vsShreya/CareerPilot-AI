package com.careerpilot.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public class AnalysisDtos {
    public record AnalyzeResumeRequest(@NotNull Long resumeId, @NotNull Long jobId) {}

    public record ResumeAnalysisResponse(Long id, Long resumeId, Long jobId, String company, String jobTitle,
                                         Integer matchScore, List<String> matchedSkills, List<String> missingSkills,
                                         String experienceAnalysis, List<String> recommendations,
                                         List<String> interviewTopics, Instant createdAt) {}
}
