package com.skillfactory.platform.service;

import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Lesson;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.entity.Tag;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.exception.ResourceNotFoundException;
import com.skillfactory.platform.repository.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseService.class);

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final TagRepository tagRepository;

    @Autowired
    public CourseService(CourseRepository courseRepository,
                         UserRepository userRepository,
                         CategoryRepository categoryRepository,
                         ModuleRepository moduleRepository,
                         LessonRepository lessonRepository,
                         TagRepository tagRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional
    public Course createCourse(String title, String description, Long teacherId, Long categoryId) {
        logger.debug("Creating course: title={}, teacherId={}, categoryId={}", title, teacherId, categoryId);

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> {
                    logger.error("Teacher not found with id: {}", teacherId);
                    return new ResourceNotFoundException("Teacher not found");
                });

        if (teacher.getRole() != User.UserRole.TEACHER && teacher.getRole() != User.UserRole.ADMIN) {
            logger.warn("User {} is not a teacher or admin, role: {}", teacherId, teacher.getRole());
            throw new RuntimeException("User is not a teacher");
        }

        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> {
                        logger.error("Category not found with id: {}", categoryId);
                        return new ResourceNotFoundException("Category not found");
                    });
        }

        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setTeacher(teacher);
        course.setCategory(category);
        course.setStartDate(LocalDate.now());

        Course savedCourse = courseRepository.save(course);
        logger.info("Course created successfully: id={}, title={}", savedCourse.getId(), savedCourse.getTitle());
        return savedCourse;
    }

    @Transactional
    public Module addModuleToCourse(Long courseId, String title, String description, Integer orderIndex) {
        logger.debug("Adding module to course: courseId={}, title={}, orderIndex={}", courseId, title, orderIndex);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found");
                });

        Module module = new Module();
        module.setCourse(course);
        module.setTitle(title);
        module.setDescription(description);
        module.setOrderIndex(orderIndex);

        course.getModules().add(module);

        Module savedModule = moduleRepository.save(module);
        logger.info("Module added to course: moduleId={}, courseId={}, title={}", savedModule.getId(), courseId, title);
        return savedModule;
    }

    @Transactional
    public Lesson addLessonToModule(Long moduleId, String title, String content, String videoUrl) {
        logger.debug("Adding lesson to module: moduleId={}, title={}", moduleId, title);

        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> {
                    logger.error("Module not found with id: {}", moduleId);
                    return new ResourceNotFoundException("Module not found");
                });

        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setVideoUrl(videoUrl);

        module.getLessons().add(lesson);

        Lesson savedLesson = lessonRepository.save(lesson);
        logger.info("Lesson added to module: lessonId={}, moduleId={}, title={}", savedLesson.getId(), moduleId, title);
        return savedLesson;
    }

    @Transactional
    public Course updateCourse(Long courseId, String title, String description) {
        logger.debug("Updating course: courseId={}, title={}", courseId, title);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found");
                });

        if (title != null) {
            course.setTitle(title);
        }
        if (description != null) {
            course.setDescription(description);
        }

        Course updatedCourse = courseRepository.save(course);
        logger.info("Course updated: courseId={}, newTitle={}", courseId, title);
        return updatedCourse;
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        logger.debug("Deleting course: courseId={}", courseId);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found");
                });

        courseRepository.delete(course);
        logger.info("Course deleted: courseId={}, title={}", courseId, course.getTitle());
    }

    public Course getCourseById(Long courseId) {
        logger.debug("Getting course by id: {}", courseId);
        return courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found");
                });
    }

    public Course getCourseWithModules(Long courseId) {
        return courseRepository.findByIdWithModules(courseId);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> getCoursesByCategory(Long categoryId) {
        return courseRepository.findByCategoryId(categoryId);
    }

    @Transactional
    public Course addTagToCourse(Long courseId, String tagName) {
        logger.debug("Adding tag to course: courseId={}, tagName={}", courseId, tagName);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found");
                });

        Tag tag = tagRepository.findByName(tagName)
                .orElseGet(() -> {
                    Tag newTag = new Tag();
                    newTag.setName(tagName);
                    return tagRepository.save(newTag);
                });

        course.getTags().add(tag);
        Course updatedCourse = courseRepository.save(course);
        logger.info("Tag added to course: courseId={}, tagName={}", courseId, tagName);
        return updatedCourse;
    }
}
