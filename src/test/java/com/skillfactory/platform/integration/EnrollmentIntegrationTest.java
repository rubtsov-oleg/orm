package com.skillfactory.platform.integration;

import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Enrollment;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.repository.*;
import com.skillfactory.platform.service.CourseService;
import com.skillfactory.platform.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnrollmentIntegrationTest {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    private User teacher;
    private User student;
    private Category category;
    private Course course;

    @BeforeEach
    void setUp() {
        teacher = new User();
        teacher.setName("John Teacher");
        teacher.setEmail("teacherTest@example.com");
        teacher.setRole(User.UserRole.TEACHER);
        teacher = userRepository.save(teacher);

        student = new User();
        student.setName("Jane Student");
        student.setEmail("studentTest@example.com");
        student.setRole(User.UserRole.STUDENT);
        student = userRepository.save(student);

        category = new Category();
        category.setName("ProgrammingTest");
        category = categoryRepository.save(category);

        course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java",
                teacher.getId(),
                category.getId()
        );
    }

    @Test
    void testEnrollStudent() {
        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getId());

        assertNotNull(enrollment.getId());
        assertEquals(student.getId(), enrollment.getStudent().getId());
        assertEquals(course.getId(), enrollment.getCourse().getId());
        assertEquals(Enrollment.EnrollmentStatus.ACTIVE, enrollment.getStatus());
    }

    @Test
    void testDuplicateEnrollment() {
        enrollmentService.enrollStudent(course.getId(), student.getId());

        assertThrows(RuntimeException.class, () -> {
            enrollmentService.enrollStudent(course.getId(), student.getId());
        });
    }

    @Test
    void testGetEnrollmentsByStudent() {
        enrollmentService.enrollStudent(course.getId(), student.getId());

        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student.getId());

        assertEquals(1, enrollments.size());
        assertEquals(course.getId(), enrollments.get(0).getCourse().getId());
    }

    @Test
    void testGetEnrollmentsByCourse() {
        enrollmentService.enrollStudent(course.getId(), student.getId());

        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByCourse(course.getId());

        assertEquals(1, enrollments.size());
        assertEquals(student.getId(), enrollments.get(0).getStudent().getId());
    }

    @Test
    void testUnenrollStudent() {
        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getId());
        Long enrollmentId = enrollment.getId();

        enrollmentService.unenrollStudent(course.getId(), student.getId());

        assertFalse(enrollmentRepository.existsById(enrollmentId));
    }
}
