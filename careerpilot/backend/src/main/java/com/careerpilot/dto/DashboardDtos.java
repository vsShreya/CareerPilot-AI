package com.careerpilot.dto;

import java.util.List;

public class DashboardDtos {
    public record DashboardStats(long totalApplications, long applied, long assessments, long interviews,
                                 long offers, long rejected, double averageResumeScore,
                                 List<JobDtos.JobResponse> recentApplications,
                                 List<AnalysisDtos.ResumeAnalysisResponse> recentAnalyses,
                                 List<InterviewDtos.InterviewResponse> recentInterviews) {}
}
