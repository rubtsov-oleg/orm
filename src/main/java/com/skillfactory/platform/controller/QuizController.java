package com.skillfactory.platform.controller;

import com.skillfactory.platform.dto.AddAnswerOptionRequest;
import com.skillfactory.platform.dto.AddQuestionRequest;
import com.skillfactory.platform.dto.CreateQuizRequest;
import com.skillfactory.platform.dto.SubmitQuizRequest;
import com.skillfactory.platform.entity.AnswerOption;
import com.skillfactory.platform.entity.Question;
import com.skillfactory.platform.entity.Quiz;
import com.skillfactory.platform.entity.QuizSubmission;
import com.skillfactory.platform.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@Tag(name = "Quizzes", description = "API для управления тестами и викторинами")
public class QuizController {

    private static final Logger logger = LoggerFactory.getLogger(QuizController.class);

    private final QuizService quizService;

    @Autowired
    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @Operation(
            summary = "Создать тест",
            description = "Создает новый тест для модуля"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Тест успешно создан",
                    content = @Content(schema = @Schema(implementation = Quiz.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Модуль не найден")
    })
    @PostMapping
    public ResponseEntity<Quiz> createQuiz(@Valid @RequestBody CreateQuizRequest request) {
        logger.info("POST /api/quizzes - Creating quiz: moduleId={}, title={}", request.getModuleId(), request.getTitle());
        Quiz quiz = quizService.createQuiz(request.getModuleId(), request.getTitle(), request.getTimeLimit());
        logger.info("Quiz created successfully via API: quizId={}", quiz.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(quiz);
    }

    @Operation(
            summary = "Добавить вопрос к тесту",
            description = "Создает новый вопрос для теста"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Вопрос успешно добавлен",
                    content = @Content(schema = @Schema(implementation = Question.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Тест не найден")
    })
    @PostMapping("/{id}/questions")
    public ResponseEntity<Question> addQuestion(
            @Parameter(description = "ID теста", required = true) @PathVariable Long id,
            @Valid @RequestBody AddQuestionRequest request) {
        logger.info("POST /api/quizzes/{}/questions - Adding question: text={}, type={}",
                id, request.getText(), request.getType());
        Question question = quizService.addQuestionToQuiz(id, request.getText(), request.getType());
        logger.info("Question added successfully via API: questionId={}, quizId={}", question.getId(), id);
        return ResponseEntity.status(HttpStatus.CREATED).body(question);
    }

    @Operation(
            summary = "Добавить вариант ответа к вопросу",
            description = "Создает новый вариант ответа для вопроса"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Вариант ответа успешно добавлен",
                    content = @Content(schema = @Schema(implementation = AnswerOption.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    })
    @PostMapping("/questions/{id}/options")
    public ResponseEntity<AnswerOption> addAnswerOption(
            @Parameter(description = "ID вопроса", required = true) @PathVariable Long id,
            @Valid @RequestBody AddAnswerOptionRequest request) {
        logger.info("POST /api/quizzes/questions/{}/options - Adding answer option: text={}, isCorrect={}",
                id, request.getText(), request.getIsCorrect());
        AnswerOption option = quizService.addAnswerOption(id, request.getText(), request.getIsCorrect());
        logger.info("Answer option added successfully via API: optionId={}, questionId={}", option.getId(), id);
        return ResponseEntity.status(HttpStatus.CREATED).body(option);
    }

    @Operation(
            summary = "Пройти тест",
            description = "Отправляет ответы на тест и возвращает результат с оценкой"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Тест успешно пройден",
                    content = @Content(schema = @Schema(implementation = QuizSubmission.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Тест или студент не найдены")
    })
    @PostMapping("/{id}/submit")
    public ResponseEntity<QuizSubmission> submitQuiz(
            @Parameter(description = "ID теста", required = true) @PathVariable Long id,
            @Valid @RequestBody SubmitQuizRequest request) {
        logger.info("POST /api/quizzes/{}/submit - Submitting quiz: studentId={}", id, request.getStudentId());
        QuizSubmission submission = quizService.submitQuiz(id, request.getStudentId(), request.getAnswers());
        logger.info("Quiz submitted successfully via API: submissionId={}, score={}%", submission.getId(), submission.getScore());
        return ResponseEntity.status(HttpStatus.CREATED).body(submission);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(@PathVariable Long id) {
        try {
            Quiz quiz = quizService.getQuizById(id);
            return ResponseEntity.ok(quiz);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/students/{studentId}/submissions")
    public List<QuizSubmission> getSubmissionsByStudent(@PathVariable Long studentId) {
        return quizService.getQuizSubmissionsByStudent(studentId);
    }
}
