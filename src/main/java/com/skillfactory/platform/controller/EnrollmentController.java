package com.skillfactory.platform.controller;

import com.skillfactory.platform.dto.EnrollRequest;
import com.skillfactory.platform.dto.UpdateEnrollmentStatusRequest;
import com.skillfactory.platform.entity.Enrollment;
import com.skillfactory.platform.service.EnrollmentService;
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
@RequestMapping("/api/enrollments")
@Tag(name = "Enrollments", description = "API для управления записью студентов на курсы")
public class EnrollmentController {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentController.class);

    private final EnrollmentService enrollmentService;

    @Autowired
    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @Operation(
            summary = "Записать студента на курс",
            description = "Создает новую запись студента на курс"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Студент успешно записан на курс",
                    content = @Content(schema = @Schema(implementation = Enrollment.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или студент уже записан"),
            @ApiResponse(responseCode = "404", description = "Студент или курс не найдены")
    })
    @PostMapping
    public ResponseEntity<Enrollment> enrollStudent(@Valid @RequestBody EnrollRequest request) {
        logger.info("POST /api/enrollments - Enrolling student: studentId={}, courseId={}",
                request.getStudentId(), request.getCourseId());
        Enrollment enrollment = enrollmentService.enrollStudent(request.getCourseId(), request.getStudentId());
        logger.info("Student enrolled successfully via API: enrollmentId={}", enrollment.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollment);
    }

    @DeleteMapping("/courses/{courseId}/students/{studentId}")
    public ResponseEntity<Void> unenrollStudent(@PathVariable Long courseId, @PathVariable Long studentId) {
        enrollmentService.unenrollStudent(courseId, studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/students/{studentId}")
    public List<Enrollment> getEnrollmentsByStudent(@PathVariable Long studentId) {
        return enrollmentService.getEnrollmentsByStudent(studentId);
    }

    @GetMapping("/courses/{courseId}")
    public List<Enrollment> getEnrollmentsByCourse(@PathVariable Long courseId) {
        return enrollmentService.getEnrollmentsByCourse(courseId);
    }

    @Operation(
            summary = "Обновить статус записи",
            description = "Обновляет статус записи студента на курс"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статус успешно обновлен",
                    content = @Content(schema = @Schema(implementation = Enrollment.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Запись не найдена")
    })
    @PutMapping("/{id}/status")
    public ResponseEntity<Enrollment> updateStatus(
            @Parameter(description = "ID записи", required = true) @PathVariable Long id,
            @Valid @RequestBody UpdateEnrollmentStatusRequest request) {
        logger.info("PUT /api/enrollments/{}/status - Updating status: status={}", id, request.getStatus());
        Enrollment enrollment = enrollmentService.updateEnrollmentStatus(id, request.getStatus());
        logger.info("Enrollment status updated successfully via API: enrollmentId={}, status={}", id, request.getStatus());
        return ResponseEntity.ok(enrollment);
    }
}
