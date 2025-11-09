package com.skillfactory.platform.config;

import com.skillfactory.platform.entity.AnswerOption;
import com.skillfactory.platform.entity.Assignment;
import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Lesson;
import com.skillfactory.platform.entity.Module;
import com.skillfactory.platform.entity.Question;
import com.skillfactory.platform.entity.Quiz;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.repository.CategoryRepository;
import com.skillfactory.platform.repository.UserRepository;
import com.skillfactory.platform.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AssignmentService assignmentService;
    private final QuizService quizService;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public DataInitializer(UserService userService,
                           CourseService courseService,
                           EnrollmentService enrollmentService,
                           AssignmentService assignmentService,
                           QuizService quizService,
                           CategoryRepository categoryRepository,
                           UserRepository userRepository) {
        this.userService = userService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.assignmentService = assignmentService;
        this.quizService = quizService;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        logger.info("Starting data initialization...");

        if (userRepository.count() > 0) {
            logger.info("Data already exists. Skipping initialization.");
            return;
        }

        logger.debug("Creating categories");
        Category programming = categoryRepository.findByName("Programming")
                .orElseGet(() -> {
                    Category cat = new Category();
                    cat.setName("Programming");
                    return categoryRepository.save(cat);
                });

        Category design = categoryRepository.findByName("Design")
                .orElseGet(() -> {
                    Category cat = new Category();
                    cat.setName("Design");
                    return categoryRepository.save(cat);
                });

        logger.debug("Creating users");
        User teacher1 = userRepository.findByEmail("teacher@example.com")
                .orElseGet(() -> userService.createUser("John Teacher", "teacher@example.com", User.UserRole.TEACHER));

        User student1 = userRepository.findByEmail("student@example.com")
                .orElseGet(() -> userService.createUser("Jane Student", "student@example.com", User.UserRole.STUDENT));

        User student2 = userRepository.findByEmail("bob@example.com")
                .orElseGet(() -> userService.createUser("Bob Student", "bob@example.com", User.UserRole.STUDENT));

        logger.debug("Creating profiles");
        if (teacher1.getProfile() == null) {
            userService.createProfile(teacher1.getId(), "Experienced Java developer", null, "+1234567890");
        }
        if (student1.getProfile() == null) {
            userService.createProfile(student1.getId(), "Learning Java", null, null);
        }

        logger.debug("Creating course");
        Course course = courseService.getAllCourses().stream()
                .filter(c -> "Java Fundamentals".equals(c.getTitle()))
                .findFirst()
                .orElseGet(() -> courseService.createCourse(
                        "Java Fundamentals",
                        "Learn the basics of Java programming",
                        teacher1.getId(),
                        programming.getId()
                ));

        logger.debug("Adding tags to course");
        if (course.getTags().stream().noneMatch(t -> "Java".equals(t.getName()))) {
            courseService.addTagToCourse(course.getId(), "Java");
        }
        if (course.getTags().stream().noneMatch(t -> "Beginner".equals(t.getName()))) {
            courseService.addTagToCourse(course.getId(), "Beginner");
        }

        logger.debug("Creating modules and lessons");
        Module module1 = course.getModules().stream()
                .filter(m -> "Module 1: Introduction".equals(m.getTitle()))
                .findFirst()
                .orElseGet(() -> courseService.addModuleToCourse(
                        course.getId(),
                        "Module 1: Introduction",
                        "Introduction to Java",
                        1
                ));

        Lesson lesson1 = module1.getLessons().stream()
                .filter(l -> "Lesson 1: What is Java?".equals(l.getTitle()))
                .findFirst()
                .orElseGet(() -> courseService.addLessonToModule(
                        module1.getId(),
                        "Lesson 1: What is Java?",
                        "Java is a high-level programming language...",
                        "https://example.com/video1"
                ));

        if (module1.getLessons().stream().noneMatch(l -> "Lesson 2: Variables and Data Types".equals(l.getTitle()))) {
            courseService.addLessonToModule(
                    module1.getId(),
                    "Lesson 2: Variables and Data Types",
                    "Learn about variables...",
                    "https://example.com/video2"
            );
        }

        logger.debug("Creating assignment");
        Assignment assignment = lesson1.getAssignments().stream()
                .filter(a -> "Homework 1".equals(a.getTitle()))
                .findFirst()
                .orElseGet(() -> assignmentService.createAssignment(
                        lesson1.getId(),
                        "Homework 1",
                        "Write a simple Hello World program",
                        LocalDateTime.now().plusDays(7),
                        100
                ));

        logger.debug("Enrolling students to course");
        try {
            enrollmentService.enrollStudent(course.getId(), student1.getId());
        } catch (RuntimeException e) {
            logger.debug("Student {} already enrolled in course {}", student1.getId(), course.getId());
        }
        try {
            enrollmentService.enrollStudent(course.getId(), student2.getId());
        } catch (RuntimeException e) {
            logger.debug("Student {} already enrolled in course {}", student2.getId(), course.getId());
        }

        logger.debug("Submitting assignment");
        try {
            assignmentService.submitAssignment(
                    assignment.getId(),
                    student1.getId(),
                    "public class HelloWorld { public static void main(String[] args) { System.out.println(\"Hello World\"); } }",
                    null
            );
        } catch (RuntimeException e) {
            logger.debug("Assignment {} already submitted by student {}", assignment.getId(), student1.getId());
        }

        logger.debug("Creating quiz");
        Quiz quiz = module1.getQuiz() != null ? module1.getQuiz() :
                quizService.createQuiz(module1.getId(), "Module 1 Quiz", 30);

        Question question1 = quiz.getQuestions().stream()
                .filter(q -> "What is Java?".equals(q.getText()))
                .findFirst()
                .orElseGet(() -> quizService.addQuestionToQuiz(
                        quiz.getId(),
                        "What is Java?",
                        Question.QuestionType.SINGLE_CHOICE
                ));

        if (question1.getOptions().stream().noneMatch(o -> "A programming language".equals(o.getText()))) {
            quizService.addAnswerOption(question1.getId(), "A programming language", true);
        }
        if (question1.getOptions().stream().noneMatch(o -> "A coffee brand".equals(o.getText()))) {
            quizService.addAnswerOption(question1.getId(), "A coffee brand", false);
        }
        if (question1.getOptions().stream().noneMatch(o -> "An operating system".equals(o.getText()))) {
            quizService.addAnswerOption(question1.getId(), "An operating system", false);
        }

        Question question2 = quiz.getQuestions().stream()
                .filter(q -> "Java is object-oriented".equals(q.getText()))
                .findFirst()
                .orElseGet(() -> quizService.addQuestionToQuiz(
                        quiz.getId(),
                        "Java is object-oriented",
                        Question.QuestionType.SINGLE_CHOICE
                ));

        AnswerOption correctOption = question2.getOptions().stream()
                .filter(o -> "True".equals(o.getText()) && Boolean.TRUE.equals(o.getIsCorrect()))
                .findFirst()
                .orElseGet(() -> quizService.addAnswerOption(question2.getId(), "True", true));

        if (question2.getOptions().stream().noneMatch(o -> "False".equals(o.getText()))) {
            quizService.addAnswerOption(question2.getId(), "False", false);
        }

        logger.debug("Submitting quiz");
        try {
            HashMap<Long, Long> answers = new HashMap<>();
            answers.put(question1.getId(), question1.getOptions().get(0).getId());
            answers.put(question2.getId(), correctOption.getId());
            quizService.submitQuiz(quiz.getId(), student1.getId(), answers);
        } catch (RuntimeException e) {
            logger.debug("Quiz {} already submitted by student {}", quiz.getId(), student1.getId());
        }

        logger.info("Test data initialized successfully!");
    }
}
