package com.careerpilot.service;

import com.careerpilot.entity.QuestionType;

import java.util.List;

public interface AIService {
    ResumeAiResult analyzeResume(String resumeText, String jobDescription);
    List<GeneratedQuestion> generateInterviewQuestions(String jobTitle, String jobDescription, List<String> skills);
    AnswerEvaluation evaluateAnswer(String question, QuestionType type, String answer, String jobTitle, String jobDescription);

    record ResumeAiResult(int matchScore, List<String> matchedSkills, List<String> missingSkills,
                          String experienceAnalysis, List<String> recommendations, List<String> interviewTopics) {}
    record GeneratedQuestion(String question, QuestionType questionType) {}
    record AnswerEvaluation(double score, List<String> strengths, List<String> weaknesses, String feedback, String idealAnswer) {}
}
