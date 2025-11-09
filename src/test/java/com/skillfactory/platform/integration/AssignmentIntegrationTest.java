package com.skillfactory.platform.integration;

import com.skillfactory.platform.entity.Assignment;
import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Lesson;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.entity.Submission;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.repository.*;
import com.skillfactory.platform.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AssignmentIntegrationTest {

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    private User teacher;
    private User student;
    private Category category;
    private Course course;
    private Module module;
    private Lesson lesson;
    private Assignment assignment;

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

        module = courseService.addModuleToCourse(
                course.getId(),
                "Module 1",
                "Description",
                1
        );

        lesson = courseService.addLessonToModule(
                module.getId(),
                "Lesson 1",
                "Content",
                null
        );

        assignment = assignmentService.createAssignment(
                lesson.getId(),
                "Homework 1",
                "Complete the exercises",
                LocalDateTime.now().plusDays(7),
                100
        );
    }

    @Test
    void testCreateAssignment() {
        assertNotNull(assignment.getId());
        assertEquals(lesson.getId(), assignment.getLesson().getId());
        assertEquals("Homework 1", assignment.getTitle());
        assertEquals(100, assignment.getMaxScore());
    }

    @Test
    void testSubmitAssignment() {
        Submission submission = assignmentService.submitAssignment(
                assignment.getId(),
                student.getId(),
                "My solution",
                "/path/to/file"
        );

        assertNotNull(submission.getId());
        assertEquals(assignment.getId(), submission.getAssignment().getId());
        assertEquals(student.getId(), submission.getStudent().getId());
        assertEquals("My solution", submission.getContent());
    }

    @Test
    void testDuplicateSubmission() {
        assignmentService.submitAssignment(
                assignment.getId(),
                student.getId(),
                "First solution",
                null
        );

        assertThrows(RuntimeException.class, () -> {
            assignmentService.submitAssignment(
                    assignment.getId(),
                    student.getId(),
                    "Second solution",
                    null
            );
        });
    }

    @Test
    void testGradeSubmission() {
        Submission submission = assignmentService.submitAssignment(
                assignment.getId(),
                student.getId(),
                "My solution",
                null
        );

        Submission graded = assignmentService.gradeSubmission(
                submission.getId(),
                85,
                "Good work!"
        );

        assertEquals(85, graded.getScore());
        assertEquals("Good work!", graded.getFeedback());
    }

    @Test
    void testGetSubmissionsByStudent() {
        assignmentService.submitAssignment(
                assignment.getId(),
                student.getId(),
                "Solution",
                null
        );

        List<Submission> submissions = assignmentService.getSubmissionsByStudent(student.getId());

        assertEquals(1, submissions.size());
        assertEquals(assignment.getId(), submissions.get(0).getAssignment().getId());
    }
}
