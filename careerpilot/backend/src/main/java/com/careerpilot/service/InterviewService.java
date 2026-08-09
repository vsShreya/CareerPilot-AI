package com.careerpilot.service;

import com.careerpilot.dto.InterviewDtos.*;
import com.careerpilot.entity.*;
import com.careerpilot.exception.ApiException;
import com.careerpilot.repository.InterviewQuestionRepository;
import com.careerpilot.repository.InterviewRepository;
import com.careerpilot.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InterviewService {
    private final InterviewRepository interviewRepository;
    private final InterviewQuestionRepository questionRepository;
    private final JobService jobService;
    private final CurrentUserService currentUserService;
    private final AIService aiService;
    private final MappingService mapper;

    @Transactional
    public InterviewResponse generate(GenerateInterviewRequest request) {
        Job job = jobService.findOwned(request.jobId());
        Interview interview = new Interview();
        interview.setUser(currentUserService.getCurrentUser());
        interview.setJob(job);
        List<AIService.GeneratedQuestion> generated = aiService.generateInterviewQuestions(job.getJobTitle(), job.getJobDescription(), List.of());
        generated.forEach(g -> {
            InterviewQuestion q = new InterviewQuestion();
            q.setInterview(interview);
            q.setQuestion(g.question());
            q.setQuestionType(g.questionType());
            interview.getQuestions().add(q);
        });
        return mapper.interview(interviewRepository.save(interview));
    }

    @Transactional(readOnly = true)
    public List<InterviewResponse> list() {
        return interviewRepository.findByUserOrderByCreatedAtDesc(currentUserService.getCurrentUser()).stream().map(mapper::interview).toList();
    }

    @Transactional(readOnly = true)
    public InterviewResponse get(Long id) {
        return mapper.interview(findOwned(id));
    }

    @Transactional
    public InterviewResponse answer(Long interviewId, Long questionId, AnswerRequest request) {
        Interview interview = findOwned(interviewId);
        InterviewQuestion question = questionRepository.findByIdAndInterviewId(questionId, interviewId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found"));
        AIService.AnswerEvaluation eval = aiService.evaluateAnswer(question.getQuestion(), question.getQuestionType(), request.answer(), interview.getJob().getJobTitle(), interview.getJob().getJobDescription());
        question.setAnswer(request.answer());
        question.setScore(eval.score());
        question.setStrengths(mapper.json(eval.strengths()));
        question.setWeaknesses(mapper.json(eval.weaknesses()));
        question.setFeedback(eval.feedback());
        question.setIdealAnswer(eval.idealAnswer());
        interview.setStatus(InterviewStatus.IN_PROGRESS);
        if (interview.getQuestions().stream().allMatch(q -> q.getAnswer() != null && !q.getAnswer().isBlank())) {
            interview.setStatus(InterviewStatus.COMPLETED);
            interview.setCompletedAt(Instant.now());
            interview.setTotalScore(average(interview.getQuestions()));
        }
        interviewRepository.save(interview);
        return mapper.interview(findOwned(interviewId));
    }

    @Transactional(readOnly = true)
    public ReportResponse report(Long id) {
        Interview interview = findOwned(id);
        List<InterviewQuestion> q = interview.getQuestions();
        return new ReportResponse(average(q), average(q, QuestionType.TECHNICAL), average(q, QuestionType.CODING), average(q, QuestionType.HR),
                q.stream().flatMap(x -> mapper.list(x.getStrengths()).stream()).distinct().limit(6).toList(),
                q.stream().flatMap(x -> mapper.list(x.getWeaknesses()).stream()).distinct().limit(6).toList(),
                q.stream().filter(x -> x.getScore() != null && x.getScore() < 7).map(x -> x.getQuestionType().name().toLowerCase()).distinct().toList(),
                q.stream().map(mapper::question).toList());
    }

    private Interview findOwned(Long id) {
        return interviewRepository.findWithQuestionsByIdAndUser(id, currentUserService.getCurrentUser())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Interview not found"));
    }

    private double average(List<InterviewQuestion> questions) {
        return questions.stream().filter(q -> q.getScore() != null).mapToDouble(InterviewQuestion::getScore).average().orElse(0) * 10;
    }

    private double average(List<InterviewQuestion> questions, QuestionType type) {
        return questions.stream().filter(q -> q.getQuestionType() == type && q.getScore() != null).mapToDouble(InterviewQuestion::getScore).average().orElse(0) * 10;
    }
}
