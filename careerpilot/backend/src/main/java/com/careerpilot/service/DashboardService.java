package com.careerpilot.service;

import com.careerpilot.dto.DashboardDtos.DashboardStats;
import com.careerpilot.entity.ApplicationStatus;
import com.careerpilot.entity.User;
import com.careerpilot.repository.*;
import com.careerpilot.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final CurrentUserService currentUserService;
    private final JobRepository jobRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final InterviewRepository interviewRepository;
    private final MappingService mapper;

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        User user = currentUserService.getCurrentUser();
        var jobs = jobRepository.findByUserOrderByApplicationDateDesc(user);
        var analyses = analysisRepository.findByUser(user);
        var interviews = interviewRepository.findByUserOrderByCreatedAtDesc(user);
        return new DashboardStats(jobs.size(),
                jobRepository.countByUserAndStatus(user, ApplicationStatus.APPLIED),
                jobRepository.countByUserAndStatus(user, ApplicationStatus.ASSESSMENT),
                jobRepository.countByUserAndStatus(user, ApplicationStatus.INTERVIEW),
                jobRepository.countByUserAndStatus(user, ApplicationStatus.OFFER),
                jobRepository.countByUserAndStatus(user, ApplicationStatus.REJECTED),
                Math.round(analysisRepository.averageScore(user) * 10.0) / 10.0,
                jobs.stream().limit(5).map(mapper::job).toList(),
                analyses.stream().limit(5).map(mapper::analysis).toList(),
                interviews.stream().limit(5).map(mapper::interview).toList());
    }
}
