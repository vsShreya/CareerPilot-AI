package com.careerpilot.repository;

import com.careerpilot.entity.Interview;
import com.careerpilot.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    @EntityGraph(attributePaths = {"questions", "job"})
    List<Interview> findByUserOrderByCreatedAtDesc(User user);

    @EntityGraph(attributePaths = {"questions", "job"})
    Optional<Interview> findWithQuestionsByIdAndUser(Long id, User user);

    long countByUser(User user);
}
