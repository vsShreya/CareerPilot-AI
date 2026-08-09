package com.careerpilot.dto;

import com.careerpilot.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;

public class JobDtos {
    public record JobRequest(
            @NotBlank String company,
            @NotBlank String jobTitle,
            @NotBlank String jobDescription,
            String location,
            @NotNull LocalDate applicationDate,
            @NotNull ApplicationStatus status) {}

    public record StatusRequest(@NotNull ApplicationStatus status) {}

    public record JobResponse(Long id, String company, String jobTitle, String jobDescription, String location,
                              LocalDate applicationDate, ApplicationStatus status, Instant createdAt, Instant updatedAt,
                              Integer latestMatchScore) {}
}
