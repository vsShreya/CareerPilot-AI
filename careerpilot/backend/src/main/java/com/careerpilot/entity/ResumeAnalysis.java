package com.careerpilot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter
@Setter
@Entity
public class ResumeAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Resume resume;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Job job;

    @Column(nullable = false)
    private Integer matchScore;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String matchedSkills;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String missingSkills;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String experienceAnalysis;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String interviewTopics;

    @CreationTimestamp
    private Instant createdAt;
}
