package com.careerpilot.controller;

import com.careerpilot.dto.InterviewDtos.*;
import com.careerpilot.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {
    private final InterviewService interviewService;

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse generate(@Valid @RequestBody GenerateInterviewRequest request) {
        return interviewService.generate(request);
    }

    @GetMapping
    public List<InterviewResponse> list() {
        return interviewService.list();
    }

    @GetMapping("/{id}")
    public InterviewResponse get(@PathVariable Long id) {
        return interviewService.get(id);
    }

    @PostMapping("/{id}/questions/{questionId}/answer")
    public InterviewResponse answer(@PathVariable Long id, @PathVariable Long questionId, @Valid @RequestBody AnswerRequest request) {
        return interviewService.answer(id, questionId, request);
    }

    @GetMapping("/{id}/report")
    public ReportResponse report(@PathVariable Long id) {
        return interviewService.report(id);
    }
}
