package com.skillfactory.platform.service;

import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.CourseReview;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.exception.ResourceNotFoundException;
import com.skillfactory.platform.repository.CourseRepository;
import com.skillfactory.platform.repository.CourseReviewRepository;
import com.skillfactory.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CourseReviewService {

    private static final Logger logger = LoggerFactory.getLogger(CourseReviewService.class);

    private final CourseReviewRepository courseReviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Autowired
    public CourseReviewService(CourseReviewRepository courseReviewRepository,
                               CourseRepository courseRepository,
                               UserRepository userRepository) {
        this.courseReviewRepository = courseReviewRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CourseReview createReview(Long courseId, Long studentId, Integer rating, String comment) {
        logger.debug("Creating review: courseId={}, studentId={}, rating={}", courseId, studentId, rating);

        if (rating < 1 || rating > 5) {
            logger.warn("Invalid rating: {} (must be between 1 and 5)", rating);
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found");
                });

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("Student not found with id: {}", studentId);
                    return new ResourceNotFoundException("Student not found");
                });

        CourseReview review = new CourseReview();
        review.setCourse(course);
        review.setStudent(student);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());

        CourseReview savedReview = courseReviewRepository.save(review);
        logger.info("Review created: reviewId={}, courseId={}, studentId={}, rating={}",
                savedReview.getId(), courseId, studentId, rating);
        return savedReview;
    }

    public List<CourseReview> getReviewsByCourse(Long courseId) {
        logger.debug("Getting reviews for course: {}", courseId);
        List<CourseReview> reviews = courseReviewRepository.findByCourseId(courseId);
        logger.debug("Found {} reviews for course {}", reviews.size(), courseId);
        return reviews;
    }

    public List<CourseReview> getReviewsByStudent(Long studentId) {
        logger.debug("Getting reviews for student: {}", studentId);
        List<CourseReview> reviews = courseReviewRepository.findByStudentId(studentId);
        logger.debug("Found {} reviews for student {}", reviews.size(), studentId);
        return reviews;
    }
}
