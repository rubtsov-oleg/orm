package com.skillfactory.platform.integration;

import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.repository.*;
import com.skillfactory.platform.service.CourseService;
import org.hibernate.LazyInitializationException;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LazyLoadingTest {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private User teacher;
    private Category category;
    private Course course;

    @BeforeEach
    @Transactional
    void setUp() {
        teacher = new User();
        teacher.setName("John Teacher");
        teacher.setEmail("teacherTestLazy@example.com");
        teacher.setRole(User.UserRole.TEACHER);
        teacher = userRepository.save(teacher);

        category = new Category();
        category.setName("ProgrammingTestLazy");
        category = categoryRepository.save(category);

        course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java",
                teacher.getId(),
                category.getId()
        );

        courseService.addModuleToCourse(course.getId(), "Module 1", "Description", 1);
    }

    @Test
    @Transactional
    void testLazyLoadingWorksInTransaction() {
        Course loadedCourse = courseRepository.findById(course.getId()).orElseThrow();

        assertDoesNotThrow(() -> {
            List<Module> modules = loadedCourse.getModules();
            assertEquals(1, modules.size());
        });
    }

    @Test
    @Transactional
    void testEagerFetchWithQuery() {
        Course courseWithModules = courseRepository.findByIdWithModules(course.getId());

        assertNotNull(courseWithModules);
        assertDoesNotThrow(() -> {
            List<Module> modules = courseWithModules.getModules();
            assertEquals(1, modules.size());
        });
    }

    @Test
    void testLazyInitializationExceptionOutsideTransaction() {
        Course loadedCourse = transactionTemplate.execute(status -> {
            return courseRepository.findById(course.getId()).orElseThrow();
        });

        assertThrows(LazyInitializationException.class, () -> {
            List<Module> modules = loadedCourse.getModules();
            modules.size();
        });
    }
}
