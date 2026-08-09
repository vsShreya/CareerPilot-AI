package com.careerpilot.repository;

import com.careerpilot.entity.ApplicationStatus;
import com.careerpilot.entity.Job;
import com.careerpilot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByUserOrderByApplicationDateDesc(User user);
    Optional<Job> findByIdAndUser(Long id, User user);
    long countByUserAndStatus(User user, ApplicationStatus status);
}
