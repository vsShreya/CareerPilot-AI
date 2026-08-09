package com.careerpilot.service;

import com.careerpilot.dto.AnalysisDtos.*;
import com.careerpilot.entity.Job;
import com.careerpilot.entity.Resume;
import com.careerpilot.entity.ResumeAnalysis;
import com.careerpilot.entity.User;
import com.careerpilot.repository.ResumeAnalysisRepository;
import com.careerpilot.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalysisService {
    private final ResumeService resumeService;
    private final JobService jobService;
    private final ResumeAnalysisRepository analysisRepository;
    private final CurrentUserService currentUserService;
    private final AIService aiService;
    private final MappingService mapper;

    @Transactional
    public ResumeAnalysisResponse analyze(AnalyzeResumeRequest request) {
        Resume resume = resumeService.findOwned(request.resumeId());
        Job job = jobService.findOwned(request.jobId());
        AIService.ResumeAiResult result = aiService.analyzeResume(resume.getExtractedText(), job.getJobDescription());
        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setResume(resume);
        analysis.setJob(job);
        analysis.setMatchScore(result.matchScore());
        analysis.setMatchedSkills(mapper.json(result.matchedSkills()));
        analysis.setMissingSkills(mapper.json(result.missingSkills()));
        analysis.setExperienceAnalysis(result.experienceAnalysis());
        analysis.setRecommendations(mapper.json(result.recommendations()));
        analysis.setInterviewTopics(mapper.json(result.interviewTopics()));
        return mapper.analysis(analysisRepository.save(analysis));
    }

    @Transactional(readOnly = true)
    public List<ResumeAnalysisResponse> list() {
        User user = currentUserService.getCurrentUser();
        return analysisRepository.findByUser(user).stream().map(mapper::analysis).toList();
    }

    @Transactional(readOnly = true)
    public ResumeAnalysisResponse get(Long id) {
        User user = currentUserService.getCurrentUser();
        return mapper.analysis(analysisRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new com.careerpilot.exception.ApiException(org.springframework.http.HttpStatus.NOT_FOUND, "Analysis not found")));
    }
}
