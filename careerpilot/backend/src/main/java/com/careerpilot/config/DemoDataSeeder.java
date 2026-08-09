package com.careerpilot.config;

import com.careerpilot.entity.*;
import com.careerpilot.repository.*;
import com.careerpilot.service.MappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.demo-seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements CommandLineRunner {
    public static final String DEMO_EMAIL = "demo@careerpilot.ai";
    public static final String DEMO_PASSWORD = "Demo@12345";

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final InterviewRepository interviewRepository;
    private final PasswordEncoder passwordEncoder;
    private final MappingService mapper;

    @Override
    @Transactional
    public void run(String... args) {
        User user = userRepository.findByEmail(DEMO_EMAIL).orElseGet(this::createDemoUser);
        List<Job> jobs = ensureJobs(user);
        Resume resume = ensureResume(user);
        ensureAnalyses(user, resume, jobs);
        ensureInterview(user, jobs.stream().filter(j -> j.getStatus() == ApplicationStatus.INTERVIEW).findFirst().orElse(jobs.get(0)));
    }

    private User createDemoUser() {
        User user = new User();
        user.setName("Aarav Mehta");
        user.setEmail(DEMO_EMAIL);
        user.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
        return userRepository.save(user);
    }

    private List<Job> ensureJobs(User user) {
        List<Job> existing = jobRepository.findByUserOrderByApplicationDateDesc(user);
        createJobIfMissing(existing, user, "Infosys", "Java Backend Developer", "Bengaluru", LocalDate.now().minusDays(3), ApplicationStatus.INTERVIEW,
                "Build Java 17 Spring Boot REST APIs with Spring Security, JWT, MySQL, JPA, Docker, unit tests, and production debugging.");
        createJobIfMissing(existing, user, "Zoho", "Full Stack Developer", "Chennai", LocalDate.now().minusDays(8), ApplicationStatus.ASSESSMENT,
                "Develop React dashboards and Spring Boot services. Requires JavaScript, React, REST APIs, SQL, Git, testing, and clean UI implementation.");
        createJobIfMissing(existing, user, "Tata Consultancy Services", "Software Engineer", "Pune", LocalDate.now().minusDays(15), ApplicationStatus.APPLIED,
                "Entry-level software engineering role focused on Java, SQL, data structures, REST APIs, agile delivery, and customer-facing enterprise systems.");
        createJobIfMissing(existing, user, "Fractal Analytics", "Data Analyst", "Mumbai", LocalDate.now().minusDays(21), ApplicationStatus.OFFER,
                "Analyze business data using SQL, Python, dashboards, statistics, stakeholder communication, and actionable reporting.");
        createJobIfMissing(existing, user, "Wipro AI Labs", "AI/ML Engineer", "Hyderabad", LocalDate.now().minusDays(28), ApplicationStatus.REJECTED,
                "Prototype ML-backed applications using Python, APIs, model evaluation, data preprocessing, cloud deployment, and responsible AI practices.");
        return jobRepository.findByUserOrderByApplicationDateDesc(user);
    }

    private void createJobIfMissing(List<Job> existing, User user, String company, String title, String location, LocalDate date, ApplicationStatus status, String description) {
        boolean present = existing.stream().anyMatch(j -> j.getCompany().equalsIgnoreCase(company) && j.getJobTitle().equalsIgnoreCase(title));
        if (present) return;
        Job job = new Job();
        job.setUser(user);
        job.setCompany(company);
        job.setJobTitle(title);
        job.setLocation(location);
        job.setApplicationDate(date);
        job.setStatus(status);
        job.setJobDescription(description);
        jobRepository.save(job);
    }

    private Resume ensureResume(User user) {
        return resumeRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .filter(r -> r.getFileName().equals("Aarav-Mehta-Backend-Resume.pdf"))
                .findFirst()
                .orElseGet(() -> {
                    Resume resume = new Resume();
                    resume.setUser(user);
                    resume.setFileName("Aarav-Mehta-Backend-Resume.pdf");
                    resume.setExtractedText("""
                            Aarav Mehta
                            Final-year Computer Science student focused on Java backend and full-stack product engineering.
                            Skills: Java, Spring Boot, Spring Security, JWT, REST APIs, MySQL, JPA, Hibernate, React, JavaScript, Git, Docker, SQL, JUnit.
                            Projects: Career assistant dashboard using React, Spring Boot, JWT authentication, PDF resume parsing, and MySQL.
                            Experience: Built REST APIs, implemented ownership checks, wrote unit and integration tests, and deployed local Docker-backed applications.
                            """);
                    return resumeRepository.save(resume);
                });
    }

    private void ensureAnalyses(User user, Resume resume, List<Job> jobs) {
        for (Job job : jobs.stream().limit(4).toList()) {
            boolean present = analysisRepository.findByJobIdAndUser(job.getId(), user).stream()
                    .anyMatch(a -> a.getResume().getId().equals(resume.getId()));
            if (present) continue;
            ResumeAnalysis analysis = new ResumeAnalysis();
            analysis.setResume(resume);
            analysis.setJob(job);
            int score = switch (job.getJobTitle()) {
                case "Java Backend Developer" -> 88;
                case "Full Stack Developer" -> 81;
                case "Software Engineer" -> 76;
                default -> 64;
            };
            analysis.setMatchScore(score);
            analysis.setMatchedSkills(mapper.json(List.of("Java", "Spring Boot", "REST APIs", "MySQL", "React", "Git")));
            analysis.setMissingSkills(mapper.json(score > 75 ? List.of("AWS", "Microservices") : List.of("Python analytics", "Advanced statistics", "Cloud ML deployment")));
            analysis.setExperienceAnalysis("The resume strongly supports backend Java and full-stack fundamentals, with clear project evidence and database/API experience.");
            analysis.setRecommendations(mapper.json(List.of(
                    "Add measurable outcomes to the project bullets.",
                    "Highlight Docker and deployment experience more visibly.",
                    "Tailor the skills section to mirror the target job description.")));
            analysis.setInterviewTopics(mapper.json(List.of("Spring Security", "JWT authentication", "JPA relationships", "REST API design", "SQL optimization")));
            analysisRepository.save(analysis);
        }
    }

    private void ensureInterview(User user, Job job) {
        boolean present = interviewRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .anyMatch(i -> i.getJob().getId().equals(job.getId()));
        if (present) return;
        Interview interview = new Interview();
        interview.setUser(user);
        interview.setJob(job);
        interview.setStatus(InterviewStatus.COMPLETED);
        interview.setCompletedAt(Instant.now());
        interview.setTotalScore(82.0);
        addQuestion(interview, QuestionType.TECHNICAL, "Explain how Spring Security validates JWTs in a stateless API.", 8.5);
        addQuestion(interview, QuestionType.TECHNICAL, "How do you model one-to-many relationships in JPA without JSON serialization issues?", 8.0);
        addQuestion(interview, QuestionType.TECHNICAL, "What causes LazyInitializationException and how do you fix it cleanly?", 8.5);
        addQuestion(interview, QuestionType.TECHNICAL, "How would you design error handling for a REST API?", 8.0);
        addQuestion(interview, QuestionType.TECHNICAL, "How do you prevent users from accessing each other's records?", 8.5);
        addQuestion(interview, QuestionType.CODING, "Design filtering for job applications by status, company, and title.", 8.0);
        addQuestion(interview, QuestionType.CODING, "Find missing skills by comparing resume keywords to job requirements.", 7.5);
        addQuestion(interview, QuestionType.CODING, "Calculate interview category scores from question-level scores.", 8.0);
        addQuestion(interview, QuestionType.HR, "Tell me about a project you are proud of.", 8.5);
        addQuestion(interview, QuestionType.HR, "Why are you interested in this backend role?", 8.0);
        interviewRepository.save(interview);
    }

    private void addQuestion(Interview interview, QuestionType type, String text, double score) {
        InterviewQuestion question = new InterviewQuestion();
        question.setInterview(interview);
        question.setQuestionType(type);
        question.setQuestion(text);
        question.setAnswer("A structured answer covering the concept, trade-offs, implementation details, and a practical example.");
        question.setScore(score);
        question.setStrengths(mapper.json(List.of("Clear structure", "Relevant technical detail")));
        question.setWeaknesses(mapper.json(List.of("Add more edge cases", "Include a concise real-world example")));
        question.setFeedback("Strong answer with practical grounding. Improve by adding more specificity around trade-offs and production concerns.");
        question.setIdealAnswer("A strong answer should define the concept, explain the implementation path, identify trade-offs, and connect the decision to the role.");
        interview.getQuestions().add(question);
    }
}
