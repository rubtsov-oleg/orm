package com.skillfactory.platform.service;

import com.skillfactory.platform.entity.Category;
import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.exception.ResourceNotFoundException;
import com.skillfactory.platform.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private CourseService courseService;

    private User teacher;
    private Category category;

    @BeforeEach
    void setUp() {
        teacher = new User();
        teacher.setId(1L);
        teacher.setName("John Teacher");
        teacher.setEmail("teacher@test.com");
        teacher.setRole(User.UserRole.TEACHER);

        category = new Category();
        category.setId(1L);
        category.setName("Programming");
    }

    @Test
    void testCreateCourse_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> {
            Course course = invocation.getArgument(0);
            course.setId(1L);
            return course;
        });

        Course result = courseService.createCourse(
                "Java Basics",
                "Introduction to Java",
                1L,
                1L
        );

        assertNotNull(result);
        assertEquals("Java Basics", result.getTitle());
        assertEquals(teacher, result.getTeacher());
        assertEquals(category, result.getCategory());
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void testCreateCourse_TeacherNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            courseService.createCourse("Java Basics", "Description", 1L, 1L);
        });
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    void testCreateCourse_CategoryNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            courseService.createCourse("Java Basics", "Description", 1L, 1L);
        });
    }

    @Test
    void testGetCourseById_Success() {
        Course course = new Course();
        course.setId(1L);
        course.setTitle("Java Basics");
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        Course result = courseService.getCourseById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Java Basics", result.getTitle());
    }

    @Test
    void testGetCourseById_NotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            courseService.getCourseById(1L);
        });
    }
}
