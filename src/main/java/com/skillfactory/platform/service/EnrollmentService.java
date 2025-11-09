package com.skillfactory.platform.service;

import com.skillfactory.platform.entity.Course;
import com.skillfactory.platform.entity.Enrollment;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.exception.ResourceNotFoundException;
import com.skillfactory.platform.repository.CourseRepository;
import com.skillfactory.platform.repository.EnrollmentRepository;
import com.skillfactory.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EnrollmentService {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentService.class);

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Autowired
    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             UserRepository userRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public Enrollment enrollStudent(Long courseId, Long studentId) {
        logger.debug("Enrolling student: studentId={}, courseId={}", studentId, courseId);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("Student not found with id: {}", studentId);
                    return new ResourceNotFoundException("Student not found");
                });

        if (student.getRole() != User.UserRole.STUDENT) {
            logger.warn("User {} is not a student, role: {}", studentId, student.getRole());
            throw new RuntimeException("User is not a student");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course not found with id: {}", courseId);
                    return new ResourceNotFoundException("Course not found");
                });

        enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .ifPresent(enrollment -> {
                    logger.warn("Student {} is already enrolled in course {}", studentId, courseId);
                    throw new RuntimeException("Student is already enrolled in this course");
                });

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollDate(LocalDateTime.now());
        enrollment.setStatus(Enrollment.EnrollmentStatus.ACTIVE);

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        logger.info("Student enrolled successfully: enrollmentId={}, studentId={}, courseId={}",
                savedEnrollment.getId(), studentId, courseId);
        return savedEnrollment;
    }

    @Transactional
    public void unenrollStudent(Long courseId, Long studentId) {
        logger.debug("Unenrolling student: studentId={}, courseId={}", studentId, courseId);

        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> {
                    logger.error("Enrollment not found: studentId={}, courseId={}", studentId, courseId);
                    return new ResourceNotFoundException("Enrollment not found");
                });

        enrollmentRepository.delete(enrollment);
        logger.info("Student unenrolled: enrollmentId={}, studentId={}, courseId={}",
                enrollment.getId(), studentId, courseId);
    }

    @Transactional
    public Enrollment updateEnrollmentStatus(Long enrollmentId, Enrollment.EnrollmentStatus status) {
        logger.debug("Updating enrollment status: enrollmentId={}, newStatus={}", enrollmentId, status);

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> {
                    logger.error("Enrollment not found with id: {}", enrollmentId);
                    return new ResourceNotFoundException("Enrollment not found");
                });
        enrollment.setStatus(status);
        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        logger.info("Enrollment status updated: enrollmentId={}, newStatus={}", enrollmentId, status);
        return updatedEnrollment;
    }

    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        logger.debug("Getting enrollments for student: {}", studentId);
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        logger.debug("Found {} enrollments for student {}", enrollments.size(), studentId);
        return enrollments;
    }

    public List<Enrollment> getEnrollmentsByCourse(Long courseId) {
        logger.debug("Getting enrollments for course: {}", courseId);
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        logger.debug("Found {} enrollments for course {}", enrollments.size(), courseId);
        return enrollments;
    }
}
