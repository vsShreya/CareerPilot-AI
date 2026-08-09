package com.careerpilot.service;

import com.careerpilot.dto.ResumeDtos.*;
import com.careerpilot.entity.Resume;
import com.careerpilot.entity.User;
import com.careerpilot.exception.ApiException;
import com.careerpilot.repository.ResumeRepository;
import com.careerpilot.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeService {
    private final ResumeRepository resumeRepository;
    private final CurrentUserService currentUserService;
    private final MappingService mapper;

    public ResumeResponse upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "Please choose a PDF resume");
        String name = file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename();
        if (!name.toLowerCase().endsWith(".pdf") || !"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF files are accepted");
        }
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            String text = new PDFTextStripper().getText(document).trim();
            if (text.isBlank()) throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "No readable text was found in this PDF");
            Resume resume = new Resume();
            resume.setFileName(name);
            resume.setExtractedText(text);
            resume.setUser(currentUserService.getCurrentUser());
            return mapper.resume(resumeRepository.save(resume));
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Unable to extract text from this PDF");
        }
    }

    public List<ResumeResponse> list() {
        User user = currentUserService.getCurrentUser();
        return resumeRepository.findByUserOrderByCreatedAtDesc(user).stream().map(mapper::resume).toList();
    }

    public ResumeDetailResponse get(Long id) {
        return mapper.resumeDetail(findOwned(id));
    }

    public void delete(Long id) {
        resumeRepository.delete(findOwned(id));
    }

    Resume findOwned(Long id) {
        User user = currentUserService.getCurrentUser();
        return resumeRepository.findByIdAndUser(id, user).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found"));
    }
}
