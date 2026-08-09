package com.careerpilot.dto;

import java.time.Instant;

public class ResumeDtos {
    public record ResumeResponse(Long id, String fileName, Instant createdAt) {}
    public record ResumeDetailResponse(Long id, String fileName, String extractedText, Instant createdAt) {}
}
