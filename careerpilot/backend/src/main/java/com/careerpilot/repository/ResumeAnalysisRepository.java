package com.careerpilot.repository;

import com.careerpilot.entity.ResumeAnalysis;
import com.careerpilot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {
    @Query("select a from ResumeAnalysis a join fetch a.resume r join fetch a.job where r.user = :user order by a.createdAt desc")
    List<ResumeAnalysis> findByUser(User user);

    @Query("select a from ResumeAnalysis a join fetch a.resume r join fetch a.job where a.id = :id and r.user = :user")
    Optional<ResumeAnalysis> findByIdAndUser(Long id, User user);

    @Query("select coalesce(avg(a.matchScore), 0) from ResumeAnalysis a where a.resume.user = :user")
    Double averageScore(User user);

    @Query("select a from ResumeAnalysis a join fetch a.resume r join fetch a.job where a.job.id = :jobId and r.user = :user order by a.createdAt desc")
    List<ResumeAnalysis> findByJobIdAndUser(Long jobId, User user);
}
