package com.skillfactory.platform.controller;

import com.skillfactory.platform.dto.AddModuleRequest;
import com.skillfactory.platform.dto.AddTagRequest;
import com.skillfactory.platform.dto.CreateCourseRequest;
import com.skillfactory.platform.dto.UpdateCourseRequest;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.service.CourseService;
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
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "API для управления курсами, модулями и уроками")
public class CourseController {

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;

    @Autowired
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @Operation(
            summary = "Создать новый курс",
            description = "Создает новый курс с указанным преподавателем и категорией"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Курс успешно создан",
                    content = @Content(schema = @Schema(implementation = Course.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Преподаватель или категория не найдены")
    })
    @PostMapping
    public ResponseEntity<Course> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        logger.info("POST /api/courses - Creating course: title={}, teacherId={}", request.getTitle(), request.getTeacherId());
        Course course = courseService.createCourse(
                request.getTitle(),
                request.getDescription(),
                request.getTeacherId(),
                request.getCategoryId()
        );
        logger.info("Course created successfully via API: courseId={}", course.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(course);
    }

    @Operation(summary = "Получить все курсы", description = "Возвращает список всех курсов")
    @ApiResponse(responseCode = "200", description = "Список курсов успешно получен")
    @GetMapping
    public List<Course> getAllCourses() {
        logger.debug("GET /api/courses - Getting all courses");
        return courseService.getAllCourses();
    }

    @Operation(summary = "Получить курс по ID", description = "Возвращает информацию о курсе по его идентификатору")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Курс найден",
                    content = @Content(schema = @Schema(implementation = Course.class))),
            @ApiResponse(responseCode = "404", description = "Курс не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@Parameter(description = "ID курса", required = true) @PathVariable Long id) {
        logger.debug("GET /api/courses/{} - Getting course by id", id);
        Course course = courseService.getCourseById(id);
        return ResponseEntity.ok(course);
    }

    @GetMapping("/{id}/with-modules")
    public ResponseEntity<Course> getCourseWithModules(@PathVariable Long id) {
        Course course = courseService.getCourseWithModules(id);
        return ResponseEntity.ok(course);
    }

    @Operation(
            summary = "Обновить курс",
            description = "Обновляет информацию о курсе"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Курс успешно обновлен",
                    content = @Content(schema = @Schema(implementation = Course.class))),
            @ApiResponse(responseCode = "404", description = "Курс не найден")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(
            @Parameter(description = "ID курса", required = true) @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequest request) {
        logger.info("PUT /api/courses/{} - Updating course: title={}", id, request.getTitle());
        Course course = courseService.updateCourse(id, request.getTitle(), request.getDescription());
        logger.info("Course updated successfully via API: courseId={}", id);
        return ResponseEntity.ok(course);
    }

    @Operation(summary = "Удалить курс", description = "Удаляет курс и все связанные модули и уроки")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Курс успешно удален"),
            @ApiResponse(responseCode = "404", description = "Курс не найден")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@Parameter(description = "ID курса", required = true) @PathVariable Long id) {
        logger.info("DELETE /api/courses/{} - Deleting course", id);
        courseService.deleteCourse(id);
        logger.info("Course deleted successfully via API: courseId={}", id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Добавить модуль к курсу",
            description = "Создает новый модуль для курса"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Модуль успешно добавлен",
                    content = @Content(schema = @Schema(implementation = Module.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Курс не найден")
    })
    @PostMapping("/{id}/modules")
    public ResponseEntity<Module> addModule(
            @Parameter(description = "ID курса", required = true) @PathVariable Long id,
            @Valid @RequestBody AddModuleRequest request) {
        logger.info("POST /api/courses/{}/modules - Adding module: title={}, orderIndex={}",
                id, request.getTitle(), request.getOrderIndex());
        Module module = courseService.addModuleToCourse(
                id,
                request.getTitle(),
                request.getDescription(),
                request.getOrderIndex()
        );
        logger.info("Module added successfully via API: moduleId={}, courseId={}", module.getId(), id);
        return ResponseEntity.status(HttpStatus.CREATED).body(module);
    }

    @Operation(
            summary = "Добавить тег к курсу",
            description = "Добавляет тег к курсу (создает тег, если его еще нет)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тег успешно добавлен",
                    content = @Content(schema = @Schema(implementation = Course.class))),
            @ApiResponse(responseCode = "404", description = "Курс не найден")
    })
    @PostMapping("/{id}/tags")
    public ResponseEntity<Course> addTag(
            @Parameter(description = "ID курса", required = true) @PathVariable Long id,
            @Valid @RequestBody AddTagRequest request) {
        logger.info("POST /api/courses/{}/tags - Adding tag: tagName={}", id, request.getTagName());
        Course course = courseService.addTagToCourse(id, request.getTagName());
        logger.info("Tag added successfully via API: courseId={}, tagName={}", id, request.getTagName());
        return ResponseEntity.ok(course);
    }
}
