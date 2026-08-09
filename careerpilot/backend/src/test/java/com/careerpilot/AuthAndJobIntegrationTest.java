package com.careerpilot;

import com.careerpilot.entity.*;
import com.careerpilot.repository.*;
import com.careerpilot.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndJobIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired JobRepository jobRepository;
    @Autowired ResumeRepository resumeRepository;
    @Autowired ResumeAnalysisRepository analysisRepository;
    @Autowired InterviewRepository interviewRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @Test
    void registrationHashesPasswordAndLoginReturnsToken() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON)
                        .content("{\"name\":\"John\",\"email\":\"john@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("john@example.com"));

        var saved = userRepository.findByEmail("john@example.com").orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", saved.getPassword())).isTrue();

        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("{\"email\":\"john@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void jobCrudRequiresAuthAndEnforcesOwnership() throws Exception {
        mockMvc.perform(get("/api/jobs")).andExpect(status().isUnauthorized());

        String tokenA = register("a@example.com");
        String tokenB = register("b@example.com");
        String jobJson = "{\"company\":\"TCS\",\"jobTitle\":\"Java Developer\",\"jobDescription\":\"Java Spring SQL\",\"location\":\"Bengaluru\",\"applicationDate\":\"2026-08-08\",\"status\":\"APPLIED\"}";

        String response = mockMvc.perform(post("/api/jobs").header("Authorization", "Bearer " + tokenA)
                        .contentType(APPLICATION_JSON).content(jobJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.company").value("TCS"))
                .andReturn().getResponse().getContentAsString();
        String id = response.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/jobs/" + id).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void resumeUploadRejectsNonPdfFiles() throws Exception {
        String token = register("resume@example.com");
        var file = new org.springframework.mock.web.MockMultipartFile("file", "resume.txt", "text/plain", "not a pdf".getBytes());
        mockMvc.perform(multipart("/api/resumes/upload").file(file).header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Only PDF files are accepted"));
    }

    @Test
    void dashboardStatsMapsRecentAnalysesAndInterviewsWithoutLazyLoadingFailures() throws Exception {
        String token = register("dashboard@example.com");
        com.careerpilot.entity.User user = userRepository.findByEmail("dashboard@example.com").orElseThrow();
        Job job = createJob(user, "Acme Systems", "Java Backend Developer", ApplicationStatus.INTERVIEW);
        Resume resume = createResume(user);
        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setJob(job);
        analysis.setResume(resume);
        analysis.setMatchScore(84);
        analysis.setMatchedSkills("[\"Java\",\"Spring Boot\"]");
        analysis.setMissingSkills("[\"AWS\"]");
        analysis.setExperienceAnalysis("Strong backend alignment.");
        analysis.setRecommendations("[\"Add deployment details\"]");
        analysis.setInterviewTopics("[\"JWT\",\"JPA\"]");
        analysisRepository.save(analysis);
        Interview interview = new Interview();
        interview.setUser(user);
        interview.setJob(job);
        interview.setStatus(InterviewStatus.COMPLETED);
        interview.setTotalScore(80.0);
        InterviewQuestion question = new InterviewQuestion();
        question.setInterview(interview);
        question.setQuestion("Explain JWT authentication.");
        question.setQuestionType(QuestionType.TECHNICAL);
        question.setAnswer("JWT is validated statelessly.");
        question.setScore(8.0);
        question.setStrengths("[\"Relevant\"]");
        question.setWeaknesses("[\"Add details\"]");
        question.setFeedback("Good answer.");
        question.setIdealAnswer("Explain signing, claims, expiry, and filters.");
        interview.getQuestions().add(question);
        interviewRepository.save(interview);

        mockMvc.perform(get("/api/dashboard/stats").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(1))
                .andExpect(jsonPath("$.interviews").value(1))
                .andExpect(jsonPath("$.averageResumeScore").value(84.0))
                .andExpect(jsonPath("$.recentAnalyses[0].company").value("Acme Systems"))
                .andExpect(jsonPath("$.recentAnalyses[0].jobTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$.recentInterviews[0].company").value("Acme Systems"));
    }

    private Job createJob(com.careerpilot.entity.User user, String company, String title, ApplicationStatus status) {
        Job job = new Job();
        job.setUser(user);
        job.setCompany(company);
        job.setJobTitle(title);
        job.setJobDescription("Java Spring Boot MySQL JWT");
        job.setLocation("Bengaluru");
        job.setApplicationDate(LocalDate.of(2026, 8, 8));
        job.setStatus(status);
        return jobRepository.save(job);
    }

    private Resume createResume(com.careerpilot.entity.User user) {
        Resume resume = new Resume();
        resume.setUser(user);
        resume.setFileName("resume.pdf");
        resume.setExtractedText("Java Spring Boot MySQL JWT");
        return resumeRepository.save(resume);
    }

    private String register(String email) throws Exception {
        String body = "{\"name\":\"Test\",\"email\":\"" + email + "\",\"password\":\"password123\"}";
        String response = mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();
        return response.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
    }
}
