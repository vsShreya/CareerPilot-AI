package com.careerpilot.controller;

import com.careerpilot.dto.AnalysisDtos.*;
import com.careerpilot.service.AnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {
    private final AnalysisService analysisService;

    @PostMapping("/resume")
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeAnalysisResponse analyze(@Valid @RequestBody AnalyzeResumeRequest request) {
        return analysisService.analyze(request);
    }

    @GetMapping
    public List<ResumeAnalysisResponse> list() {
        return analysisService.list();
    }

    @GetMapping("/{id}")
    public ResumeAnalysisResponse get(@PathVariable Long id) {
        return analysisService.get(id);
    }
}
