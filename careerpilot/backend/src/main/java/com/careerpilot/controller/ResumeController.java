package com.careerpilot.controller;

import com.careerpilot.dto.ResumeDtos.*;
import com.careerpilot.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {
    private final ResumeService resumeService;

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeResponse upload(@RequestPart("file") MultipartFile file) {
        return resumeService.upload(file);
    }

    @GetMapping
    public List<ResumeResponse> list() {
        return resumeService.list();
    }

    @GetMapping("/{id}")
    public ResumeDetailResponse get(@PathVariable Long id) {
        return resumeService.get(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        resumeService.delete(id);
    }
}
