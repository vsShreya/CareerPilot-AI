package com.careerpilot;

import com.careerpilot.entity.QuestionType;
import com.careerpilot.service.AIService;
import com.careerpilot.service.impl.AIServiceImpl;
import com.careerpilot.config.AiProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnalysisAndInterviewServiceTest {
    private final AIService aiService = new AIServiceImpl(new AiProperties("", "https://api.openai.com/v1", "gpt-4o-mini"), new ObjectMapper());

    @Test
    void heuristicResumeAnalysisScoresSkillOverlap() {
        var result = aiService.analyzeResume("Java React SQL Git REST APIs", "Looking for Java Spring Boot SQL Docker");
        assertThat(result.matchScore()).isGreaterThan(0);
        assertThat(result.matchedSkills()).contains("java", "sql");
        assertThat(result.missingSkills()).contains("spring boot");
    }

    @Test
    void fallbackInterviewEvaluationProducesBoundedScore() {
        var result = aiService.evaluateAnswer("Explain REST", QuestionType.TECHNICAL,
                "REST uses resources, HTTP verbs, stateless communication, status codes, and clear contracts.",
                "Java Developer", "Java Spring REST");
        assertThat(result.score()).isBetween(0.0, 10.0);
        assertThat(result.feedback()).isNotBlank();
    }
}
