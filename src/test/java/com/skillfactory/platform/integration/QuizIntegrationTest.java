package com.skillfactory.platform.integration;

import com.skillfactory.platform.entity.AnswerOption;
import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.entity.Question;
import com.skillfactory.platform.entity.Quiz;
import com.skillfactory.platform.entity.QuizSubmission;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.repository.*;
import com.skillfactory.platform.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class QuizIntegrationTest {

    @Autowired
    private QuizService quizService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    private User teacher;
    private User student;
    private Category category;
    private Course course;
    private Module module;
    private Quiz quiz;
    private Question question1;
    private Question question2;
    private AnswerOption correctOption1;
    private AnswerOption wrongOption1;
    private AnswerOption correctOption2;
    private AnswerOption wrongOption2;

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

        quiz = quizService.createQuiz(module.getId(), "Module 1 Quiz", 30);

        question1 = quizService.addQuestionToQuiz(
                quiz.getId(),
                "What is Java?",
                Question.QuestionType.SINGLE_CHOICE
        );

        question2 = quizService.addQuestionToQuiz(
                quiz.getId(),
                "Select correct statements",
                Question.QuestionType.MULTIPLE_CHOICE
        );

        correctOption1 = quizService.addAnswerOption(question1.getId(), "A programming language", true);
        wrongOption1 = quizService.addAnswerOption(question1.getId(), "A coffee brand", false);

        correctOption2 = quizService.addAnswerOption(question2.getId(), "Java is object-oriented", true);
        wrongOption2 = quizService.addAnswerOption(question2.getId(), "Java is compiled", false);
    }

    @Test
    void testCreateQuiz() {
        assertNotNull(quiz.getId());
        assertEquals(module.getId(), quiz.getModule().getId());
        assertEquals("Module 1 Quiz", quiz.getTitle());
    }

    @Test
    void testAddQuestion() {
        assertNotNull(question1.getId());
        assertEquals(quiz.getId(), question1.getQuiz().getId());
        assertEquals("What is Java?", question1.getText());
    }

    @Test
    void testAddAnswerOption() {
        assertNotNull(correctOption1.getId());
        assertEquals(question1.getId(), correctOption1.getQuestion().getId());
        assertTrue(correctOption1.getIsCorrect());
    }

    @Test
    void testSubmitQuiz() {
        Map<Long, Long> answers = new HashMap<>();
        answers.put(question1.getId(), correctOption1.getId());
        answers.put(question2.getId(), correctOption2.getId());

        QuizSubmission submission = quizService.submitQuiz(
                quiz.getId(),
                student.getId(),
                answers
        );

        assertNotNull(submission.getId());
        assertEquals(quiz.getId(), submission.getQuiz().getId());
        assertEquals(student.getId(), submission.getStudent().getId());
        assertTrue(submission.getScore() > 0);
    }

    @Test
    void testQuizScoring() {
        Map<Long, Long> answers = new HashMap<>();
        answers.put(question1.getId(), correctOption1.getId());
        answers.put(question2.getId(), correctOption2.getId());

        QuizSubmission submission = quizService.submitQuiz(
                quiz.getId(),
                student.getId(),
                answers
        );

        assertEquals(100, submission.getScore());
        assertTrue(submission.getPassed());
    }
}
