package com.careerpilot.service;

import com.careerpilot.dto.AnalysisDtos.ResumeAnalysisResponse;
import com.careerpilot.dto.InterviewDtos.InterviewResponse;
import com.careerpilot.dto.InterviewDtos.QuestionResponse;
import com.careerpilot.dto.JobDtos.JobResponse;
import com.careerpilot.dto.ResumeDtos.ResumeDetailResponse;
import com.careerpilot.dto.ResumeDtos.ResumeResponse;
import com.careerpilot.entity.*;
import com.careerpilot.repository.ResumeAnalysisRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MappingService {
    private final ObjectMapper objectMapper;
    private final ResumeAnalysisRepository analysisRepository;

    public JobResponse job(Job job) {
        Integer latestScore = analysisRepository.findByJobIdAndUser(job.getId(), job.getUser()).stream()
                .findFirst().map(ResumeAnalysis::getMatchScore).orElse(null);
        return new JobResponse(job.getId(), job.getCompany(), job.getJobTitle(), job.getJobDescription(), job.getLocation(),
                job.getApplicationDate(), job.getStatus(), job.getCreatedAt(), job.getUpdatedAt(), latestScore);
    }

    public ResumeResponse resume(Resume resume) {
        return new ResumeResponse(resume.getId(), resume.getFileName(), resume.getCreatedAt());
    }

    public ResumeDetailResponse resumeDetail(Resume resume) {
        return new ResumeDetailResponse(resume.getId(), resume.getFileName(), resume.getExtractedText(), resume.getCreatedAt());
    }

    public ResumeAnalysisResponse analysis(ResumeAnalysis analysis) {
        Job job = analysis.getJob();
        return new ResumeAnalysisResponse(analysis.getId(), analysis.getResume().getId(), job.getId(), job.getCompany(), job.getJobTitle(),
                analysis.getMatchScore(), list(analysis.getMatchedSkills()), list(analysis.getMissingSkills()),
                analysis.getExperienceAnalysis(), list(analysis.getRecommendations()), list(analysis.getInterviewTopics()), analysis.getCreatedAt());
    }

    public InterviewResponse interview(Interview interview) {
        Job job = interview.getJob();
        return new InterviewResponse(interview.getId(), job.getId(), job.getCompany(), job.getJobTitle(), interview.getStatus(),
                interview.getTotalScore(), interview.getCreatedAt(), interview.getCompletedAt(),
                interview.getQuestions().stream().map(this::question).toList());
    }

    public QuestionResponse question(InterviewQuestion q) {
        return new QuestionResponse(q.getId(), q.getQuestion(), q.getQuestionType(), q.getAnswer(), q.getScore(),
                list(q.getStrengths()), list(q.getWeaknesses()), q.getFeedback(), q.getIdealAnswer());
    }

    public String json(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values == null ? List.of() : values);
        } catch (Exception ex) {
            return "[]";
        }
    }

    public List<String> list(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return List.of(json);
        }
    }
}
