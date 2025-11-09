package com.skillfactory.platform.integration;

import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Lesson;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.repository.*;
import com.skillfactory.platform.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CourseIntegrationTest {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private LessonRepository lessonRepository;

    private User teacher;
    private Category category;

    @BeforeEach
    void setUp() {
        teacher = new User();
        teacher.setName("John Teacher");
        teacher.setEmail("teacherTest@example.com");
        teacher.setRole(User.UserRole.TEACHER);
        teacher = userRepository.save(teacher);

        category = new Category();
        category.setName("ProgrammingTest" + UUID.randomUUID());
        category = categoryRepository.save(category);
    }

    @Test
    void testCreateCourse() {
        Course course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                teacher.getId(),
                category.getId()
        );

        assertNotNull(course.getId());
        assertEquals("Java Basics", course.getTitle());
        assertEquals(teacher.getId(), course.getTeacher().getId());
        assertEquals(category.getId(), course.getCategory().getId());
    }

    @Test
    void testAddModuleToCourse() {
        Course course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                teacher.getId(),
                category.getId()
        );

        Module module = courseService.addModuleToCourse(
                course.getId(),
                "Module 1: Variables",
                "Learn about variables",
                1
        );

        assertNotNull(module.getId());
        assertEquals(course.getId(), module.getCourse().getId());
        assertEquals("Module 1: Variables", module.getTitle());
    }

    @Test
    void testAddLessonToModule() {
        Course course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                teacher.getId(),
                category.getId()
        );

        Module module = courseService.addModuleToCourse(
                course.getId(),
                "Module 1: Variables",
                "Learn about variables",
                1
        );

        Lesson lesson = courseService.addLessonToModule(
                module.getId(),
                "Lesson 1: Introduction",
                "This is the first lesson",
                "https://example.com/video1"
        );

        assertNotNull(lesson.getId());
        assertEquals(module.getId(), lesson.getModule().getId());
        assertEquals("Lesson 1: Introduction", lesson.getTitle());
    }

    @Test
    void testGetAllCourses() {
        courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                teacher.getId(),
                category.getId()
        );

        courseService.createCourse(
                "Python Basics",
                "Introduction to Python programming",
                teacher.getId(),
                category.getId()
        );

        List<Course> courses = courseService.getAllCourses();
        assertTrue(courses.size() >= 2);
    }

    @Test
    void testUpdateCourse() {
        Course course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                teacher.getId(),
                category.getId()
        );

        Course updatedCourse = courseService.updateCourse(
                course.getId(),
                "Advanced Java",
                "Advanced Java programming"
        );

        assertEquals("Advanced Java", updatedCourse.getTitle());
        assertEquals("Advanced Java programming", updatedCourse.getDescription());
    }

    @Test
    void testDeleteCourse() {
        Course course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                teacher.getId(),
                category.getId()
        );

        Module module = courseService.addModuleToCourse(
                course.getId(),
                "Module 1",
                "Description",
                1
        );

        courseService.addLessonToModule(
                module.getId(),
                "Lesson 1",
                "Content",
                "https://example.com/video1"
        );

        Long courseId = course.getId();
        courseService.deleteCourse(courseId);

        assertFalse(courseRepository.findById(courseId).isPresent());
        assertFalse(moduleRepository.findById(module.getId()).isPresent());
    }

    @Test
    void testGetCourseWithModules() {
        Course course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                teacher.getId(),
                category.getId()
        );

        Module module = courseService.addModuleToCourse(
                course.getId(),
                "Module 1",
                "Description",
                1
        );

        Course courseWithModules = courseService.getCourseWithModules(course.getId());
        assertNotNull(courseWithModules);
        assertNotNull(courseWithModules.getModules());
        assertFalse(courseWithModules.getModules().isEmpty());
        assertEquals(module.getId(), courseWithModules.getModules().get(0).getId());
    }
}
