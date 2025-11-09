package com.skillfactory.platform.controller;

import com.skillfactory.platform.dto.CreateReviewRequest;
import com.skillfactory.platform.entity.CourseReview;
import com.skillfactory.platform.service.CourseReviewService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "API для управления отзывами о курсах")
public class CourseReviewController {

    private static final Logger logger = LoggerFactory.getLogger(CourseReviewController.class);

    private final CourseReviewService courseReviewService;

    @Autowired
    public CourseReviewController(CourseReviewService courseReviewService) {
        this.courseReviewService = courseReviewService;
    }

    @Operation(
            summary = "Создать отзыв о курсе",
            description = "Создает новый отзыв о курсе от студента с оценкой от 1 до 5"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Отзыв успешно создан",
                    content = @Content(schema = @Schema(implementation = CourseReview.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные (оценка должна быть от 1 до 5)"),
            @ApiResponse(responseCode = "404", description = "Курс или студент не найдены")
    })
    @PostMapping
    public ResponseEntity<CourseReview> createReview(@Valid @RequestBody CreateReviewRequest request) {
        logger.info("POST /api/reviews - Creating review: courseId={}, studentId={}, rating={}",
                request.getCourseId(), request.getStudentId(), request.getRating());
        CourseReview review = courseReviewService.createReview(
                request.getCourseId(),
                request.getStudentId(),
                request.getRating(),
                request.getComment()
        );
        logger.info("Review created successfully via API: reviewId={}", review.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    @GetMapping("/courses/{courseId}")
    public List<CourseReview> getReviewsByCourse(@PathVariable Long courseId) {
        return courseReviewService.getReviewsByCourse(courseId);
    }

    @GetMapping("/students/{studentId}")
    public List<CourseReview> getReviewsByStudent(@PathVariable Long studentId) {
        return courseReviewService.getReviewsByStudent(studentId);
    }
}
