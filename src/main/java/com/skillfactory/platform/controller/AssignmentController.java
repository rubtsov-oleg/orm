package com.skillfactory.platform.controller;

import com.skillfactory.platform.dto.CreateAssignmentRequest;
import com.skillfactory.platform.dto.GradeSubmissionRequest;
import com.skillfactory.platform.dto.SubmitAssignmentRequest;
import com.skillfactory.platform.entity.Assignment;
import com.skillfactory.platform.entity.Submission;
import com.skillfactory.platform.service.AssignmentService;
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
@RequestMapping("/api/assignments")
@Tag(name = "Assignments", description = "API для управления заданиями и решениями")
public class AssignmentController {

    private static final Logger logger = LoggerFactory.getLogger(AssignmentController.class);

    private final AssignmentService assignmentService;

    @Autowired
    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @Operation(
            summary = "Создать задание",
            description = "Создает новое задание для урока"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Задание успешно создано",
                    content = @Content(schema = @Schema(implementation = Assignment.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Урок не найден")
    })
    @PostMapping
    public ResponseEntity<Assignment> createAssignment(@Valid @RequestBody CreateAssignmentRequest request) {
        logger.info("POST /api/assignments - Creating assignment: lessonId={}, title={}", request.getLessonId(), request.getTitle());
        Assignment assignment = assignmentService.createAssignment(
                request.getLessonId(),
                request.getTitle(),
                request.getDescription(),
                request.getDueDate(),
                request.getMaxScore()
        );
        logger.info("Assignment created successfully via API: assignmentId={}", assignment.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(assignment);
    }

    @Operation(
            summary = "Отправить решение задания",
            description = "Создает новое решение задания от студента"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Решение успешно отправлено",
                    content = @Content(schema = @Schema(implementation = Submission.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или решение уже отправлено"),
            @ApiResponse(responseCode = "404", description = "Задание или студент не найдены")
    })
    @PostMapping("/{id}/submit")
    public ResponseEntity<Submission> submitAssignment(
            @Parameter(description = "ID задания", required = true) @PathVariable Long id,
            @Valid @RequestBody SubmitAssignmentRequest request) {
        logger.info("POST /api/assignments/{}/submit - Submitting assignment: studentId={}", id, request.getStudentId());
        Submission submission = assignmentService.submitAssignment(
                id,
                request.getStudentId(),
                request.getContent(),
                request.getFilePath()
        );
        logger.info("Assignment submitted successfully via API: submissionId={}", submission.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(submission);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<Submission> gradeSubmission(
            @PathVariable Long id,
            @Valid @RequestBody GradeSubmissionRequest request) {
        Submission submission = assignmentService.gradeSubmission(id, request.getScore(), request.getFeedback());
        return ResponseEntity.ok(submission);
    }

    @GetMapping("/{id}/submissions")
    public List<Submission> getSubmissionsByAssignment(@PathVariable Long id) {
        return assignmentService.getSubmissionsByAssignment(id);
    }

    @GetMapping("/students/{studentId}")
    public List<Submission> getSubmissionsByStudent(@PathVariable Long studentId) {
        return assignmentService.getSubmissionsByStudent(studentId);
    }
}
