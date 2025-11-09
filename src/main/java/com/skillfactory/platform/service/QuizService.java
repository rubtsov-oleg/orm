package com.skillfactory.platform.service;

import com.skillfactory.platform.entity.AnswerOption;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.entity.Question;
import com.skillfactory.platform.entity.Quiz;
import com.skillfactory.platform.entity.QuizSubmission;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.exception.ResourceNotFoundException;
import com.skillfactory.platform.repository.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class QuizService {

    private static final Logger logger = LoggerFactory.getLogger(QuizService.class);

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final UserRepository userRepository;

    @Autowired
    public QuizService(QuizRepository quizRepository,
                       ModuleRepository moduleRepository,
                       QuestionRepository questionRepository,
                       AnswerOptionRepository answerOptionRepository,
                       QuizSubmissionRepository quizSubmissionRepository,
                       UserRepository userRepository) {
        this.quizRepository = quizRepository;
        this.moduleRepository = moduleRepository;
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.quizSubmissionRepository = quizSubmissionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Quiz createQuiz(Long moduleId, String title, Integer timeLimit) {
        logger.debug("Creating quiz: moduleId={}, title={}, timeLimit={}", moduleId, title, timeLimit);

        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> {
                    logger.error("Module not found with id: {}", moduleId);
                    return new ResourceNotFoundException("Module not found");
                });

        quizRepository.findByModuleId(moduleId)
                .ifPresent(quiz -> {
                    logger.warn("Module {} already has a quiz with id: {}", moduleId, quiz.getId());
                    throw new RuntimeException("Module already has a quiz");
                });

        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle(title);
        quiz.setTimeLimit(timeLimit);

        Quiz savedQuiz = quizRepository.save(quiz);
        logger.info("Quiz created: quizId={}, moduleId={}, title={}", savedQuiz.getId(), moduleId, title);
        return savedQuiz;
    }

    @Transactional
    public Question addQuestionToQuiz(Long quizId, String text, Question.QuestionType type) {
        logger.debug("Adding question to quiz: quizId={}, type={}", quizId, type);

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> {
                    logger.error("Quiz not found with id: {}", quizId);
                    return new ResourceNotFoundException("Quiz not found");
                });

        Question question = new Question();
        question.setQuiz(quiz);
        question.setText(text);
        question.setType(type);

        Question savedQuestion = questionRepository.save(question);
        logger.info("Question added to quiz: questionId={}, quizId={}", savedQuestion.getId(), quizId);
        return savedQuestion;
    }

    @Transactional
    public AnswerOption addAnswerOption(Long questionId, String text, Boolean isCorrect) {
        logger.debug("Adding answer option: questionId={}, isCorrect={}", questionId, isCorrect);

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> {
                    logger.error("Question not found with id: {}", questionId);
                    return new ResourceNotFoundException("Question not found");
                });

        AnswerOption option = new AnswerOption();
        option.setQuestion(question);
        option.setText(text);
        option.setIsCorrect(isCorrect);

        AnswerOption savedOption = answerOptionRepository.save(option);
        logger.debug("Answer option added: optionId={}, questionId={}, isCorrect={}",
                savedOption.getId(), questionId, isCorrect);
        return savedOption;
    }

    @Transactional
    public QuizSubmission submitQuiz(Long quizId, Long studentId, Map<Long, Long> selectedAnswers) {
        logger.debug("Submitting quiz: quizId={}, studentId={}, answersCount={}",
                quizId, studentId, selectedAnswers.size());

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> {
                    logger.error("Quiz not found with id: {}", quizId);
                    return new ResourceNotFoundException("Quiz not found");
                });

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("Student not found with id: {}", studentId);
                    return new ResourceNotFoundException("Student not found");
                });

        List<Question> questions = questionRepository.findByQuizId(quizId);
        int correctCount = 0;
        int totalQuestions = questions.size();

        for (Question question : questions) {
            Long selectedOptionId = selectedAnswers.get(question.getId());
            if (selectedOptionId != null) {
                AnswerOption selectedOption = answerOptionRepository.findById(selectedOptionId).orElse(null);
                if (selectedOption != null && selectedOption.getIsCorrect()) {
                    correctCount++;
                }
            }
        }

        int score = totalQuestions > 0 ? (correctCount * 100) / totalQuestions : 0;
        boolean passed = score >= 60;

        QuizSubmission submission = new QuizSubmission();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setTakenAt(LocalDateTime.now());
        submission.setScore(score);
        submission.setPassed(passed);

        QuizSubmission savedSubmission = quizSubmissionRepository.save(submission);
        logger.info("Quiz submitted: submissionId={}, quizId={}, studentId={}, score={}%, passed={}",
                savedSubmission.getId(), quizId, studentId, score, passed);
        return savedSubmission;
    }

    public Quiz getQuizById(Long quizId) {
        logger.debug("Getting quiz by id: {}", quizId);
        return quizRepository.findById(quizId)
                .orElseThrow(() -> {
                    logger.error("Quiz not found with id: {}", quizId);
                    return new ResourceNotFoundException("Quiz not found");
                });
    }

    public List<QuizSubmission> getQuizSubmissionsByStudent(Long studentId) {
        logger.debug("Getting quiz submissions for student: {}", studentId);
        List<QuizSubmission> submissions = quizSubmissionRepository.findByStudentId(studentId);
        logger.debug("Found {} quiz submissions for student {}", submissions.size(), studentId);
        return submissions;
    }

    public List<QuizSubmission> getQuizSubmissionsByQuiz(Long quizId) {
        logger.debug("Getting quiz submissions for quiz: {}", quizId);
        List<QuizSubmission> submissions = quizSubmissionRepository.findByQuizId(quizId);
        logger.debug("Found {} quiz submissions for quiz {}", submissions.size(), quizId);
        return submissions;
    }
}
