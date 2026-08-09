package com.careerpilot.service.impl;

import com.careerpilot.config.AiProperties;
import com.careerpilot.entity.QuestionType;
import com.careerpilot.service.AIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {
    private final AiProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public ResumeAiResult analyzeResume(String resumeText, String jobDescription) {
        String prompt = """
                You are an expert technical recruiter and resume analyst.
                Analyze the candidate's resume against the provided job description.
                Do not invent experience, education, skills, projects, certifications, or employment history.
                Only use information actually present in the resume. Return ONLY valid JSON:
                {"matchScore": number, "matchedSkills": [], "missingSkills": [], "experienceAnalysis": "", "recommendations": [], "interviewTopics": []}
                Resume:
                %s
                Job Description:
                %s
                """.formatted(limit(resumeText), limit(jobDescription));
        JsonNode json = callAi(prompt);
        if (json != null) {
            return new ResumeAiResult(clamp(json.path("matchScore").asInt(0), 0, 100), strings(json.path("matchedSkills")),
                    strings(json.path("missingSkills")), json.path("experienceAnalysis").asText(""),
                    strings(json.path("recommendations")), strings(json.path("interviewTopics")));
        }
        return heuristicResume(resumeText, jobDescription);
    }

    @Override
    public List<GeneratedQuestion> generateInterviewQuestions(String jobTitle, String jobDescription, List<String> skills) {
        String prompt = """
                Generate exactly 10 realistic interview questions for this role. Return ONLY JSON:
                {"questions":[{"question":"","questionType":"TECHNICAL"}]}
                Use 5 TECHNICAL, 3 CODING, and 2 HR questions.
                Role: %s
                Job description: %s
                Skills: %s
                """.formatted(jobTitle, limit(jobDescription), skills);
        JsonNode json = callAi(prompt);
        if (json != null && json.has("questions")) {
            List<GeneratedQuestion> result = new ArrayList<>();
            json.get("questions").forEach(n -> result.add(new GeneratedQuestion(n.path("question").asText(), QuestionType.valueOf(n.path("questionType").asText("TECHNICAL")))));
            if (result.size() == 10) return result;
        }
        return fallbackQuestions(jobTitle);
    }

    @Override
    public AnswerEvaluation evaluateAnswer(String question, QuestionType type, String answer, String jobTitle, String jobDescription) {
        String prompt = """
                Evaluate this interview answer for correctness, relevance, depth, clarity, and completeness.
                Return ONLY JSON: {"score":8,"strengths":[],"weaknesses":[],"feedback":"","idealAnswer":""}
                Role: %s
                Question type: %s
                Question: %s
                Candidate answer: %s
                Job context: %s
                """.formatted(jobTitle, type, question, limit(answer), limit(jobDescription));
        JsonNode json = callAi(prompt);
        if (json != null) {
            return new AnswerEvaluation(clamp(json.path("score").asDouble(0), 0, 10), strings(json.path("strengths")),
                    strings(json.path("weaknesses")), json.path("feedback").asText(""), json.path("idealAnswer").asText(""));
        }
        double score = Math.min(10, Math.max(2, answer.split("\\s+").length / 18.0 + 4));
        return new AnswerEvaluation(score, List.of("Answer is relevant to the question"), List.of("Add more concrete examples and edge cases"),
                "The answer has useful direction. Improve it with specific implementation details, trade-offs, and a clearer conclusion.",
                "A strong answer should address the concept, explain the reasoning, mention trade-offs, and connect it to the role.");
    }

    private JsonNode callAi(String prompt) {
        if (properties.apiKey() == null || properties.apiKey().isBlank()) return null;
        try {
            Map<String, Object> body = Map.of("model", properties.model(), "messages", List.of(Map.of("role", "user", "content", prompt)), "temperature", 0.2);
            String response = RestClient.builder().baseUrl(properties.baseUrl()).build().post()
                    .uri("/chat/completions").contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + properties.apiKey())
                    .body(body).retrieve().body(String.class);
            String content = objectMapper.readTree(response).path("choices").get(0).path("message").path("content").asText();
            return objectMapper.readTree(content.replaceAll("^```json\\s*|\\s*```$", ""));
        } catch (Exception ex) {
            return null;
        }
    }

    private ResumeAiResult heuristicResume(String resumeText, String jobDescription) {
        Set<String> resume = keywords(resumeText);
        Set<String> job = keywords(jobDescription);
        List<String> matched = job.stream().filter(resume::contains).sorted().limit(12).toList();
        List<String> missing = job.stream().filter(s -> !resume.contains(s)).sorted().limit(10).toList();
        int score = job.isEmpty() ? 0 : (int) Math.round((matched.size() * 100.0) / Math.max(1, Math.min(job.size(), 20)));
        return new ResumeAiResult(clamp(score, 0, 100), matched, missing,
                "This analysis is based on overlap between resume text and job requirements because no AI API key is configured.",
                List.of("Add measurable project outcomes for the target role.", "Make required tools and frameworks easy to scan.", "Use job-relevant keywords naturally in experience bullets."),
                matched.stream().limit(5).toList());
    }

    private Set<String> keywords(String text) {
        List<String> common = List.of("java", "spring", "spring boot", "sql", "mysql", "react", "javascript", "api", "rest", "docker", "aws", "git", "hibernate", "jpa", "security", "jwt", "microservices", "testing", "python", "data structures");
        Set<String> out = new LinkedHashSet<>();
        String lower = text == null ? "" : text.toLowerCase();
        common.stream().filter(k -> Pattern.compile("\\b" + Pattern.quote(k) + "\\b").matcher(lower).find()).forEach(out::add);
        return out;
    }

    private List<GeneratedQuestion> fallbackQuestions(String role) {
        return List.of(
                new GeneratedQuestion("Explain the core responsibilities you would prioritize in a " + role + " role.", QuestionType.TECHNICAL),
                new GeneratedQuestion("How would you design a secure REST API for this application?", QuestionType.TECHNICAL),
                new GeneratedQuestion("Describe how you debug a production issue in a backend service.", QuestionType.TECHNICAL),
                new GeneratedQuestion("How do you structure database entities and relationships for maintainability?", QuestionType.TECHNICAL),
                new GeneratedQuestion("What testing strategy would you use before releasing this feature?", QuestionType.TECHNICAL),
                new GeneratedQuestion("Solve a problem where you must rank candidates by matching skills efficiently.", QuestionType.CODING),
                new GeneratedQuestion("Design an algorithm to remove duplicate applications while preserving history.", QuestionType.CODING),
                new GeneratedQuestion("How would you handle pagination and filtering for thousands of records?", QuestionType.CODING),
                new GeneratedQuestion("Tell me about a time you learned a new technology quickly.", QuestionType.HR),
                new GeneratedQuestion("Why are you interested in this role and company?", QuestionType.HR)
        );
    }

    private List<String> strings(JsonNode node) {
        if (node == null || !node.isArray()) return List.of();
        List<String> values = new ArrayList<>();
        node.forEach(n -> values.add(n.asText()));
        return values;
    }

    private String limit(String value) {
        if (value == null) return "";
        return value.length() > 12000 ? value.substring(0, 12000) : value;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
