package com.careerpilot.service;

import com.careerpilot.dto.JobDtos.*;
import com.careerpilot.entity.Job;
import com.careerpilot.entity.User;
import com.careerpilot.exception.ApiException;
import com.careerpilot.repository.JobRepository;
import com.careerpilot.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {
    private final JobRepository jobRepository;
    private final CurrentUserService currentUserService;
    private final MappingService mapper;

    @Transactional(readOnly = true)
    public List<JobResponse> list(String status, String company, String title) {
        User user = currentUserService.getCurrentUser();
        return jobRepository.findByUserOrderByApplicationDateDesc(user).stream()
                .filter(j -> status == null || j.getStatus().name().equalsIgnoreCase(status))
                .filter(j -> company == null || j.getCompany().toLowerCase().contains(company.toLowerCase()))
                .filter(j -> title == null || j.getJobTitle().toLowerCase().contains(title.toLowerCase()))
                .map(mapper::job).toList();
    }

    @Transactional(readOnly = true)
    public JobResponse get(Long id) {
        return mapper.job(findOwned(id));
    }

    @Transactional
    public JobResponse create(JobRequest request) {
        Job job = new Job();
        apply(job, request);
        job.setUser(currentUserService.getCurrentUser());
        return mapper.job(jobRepository.save(job));
    }

    @Transactional
    public JobResponse update(Long id, JobRequest request) {
        Job job = findOwned(id);
        apply(job, request);
        return mapper.job(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateStatus(Long id, StatusRequest request) {
        Job job = findOwned(id);
        job.setStatus(request.status());
        return mapper.job(jobRepository.save(job));
    }

    @Transactional
    public void delete(Long id) {
        jobRepository.delete(findOwned(id));
    }

    Job findOwned(Long id) {
        User user = currentUserService.getCurrentUser();
        return jobRepository.findByIdAndUser(id, user).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job application not found"));
    }

    private void apply(Job job, JobRequest request) {
        job.setCompany(request.company().trim());
        job.setJobTitle(request.jobTitle().trim());
        job.setJobDescription(request.jobDescription().trim());
        job.setLocation(request.location());
        job.setApplicationDate(request.applicationDate());
        job.setStatus(request.status());
    }
}
