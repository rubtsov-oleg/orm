package com.skillfactory.platform.service;

import com.skillfactory.platform.entity.Assignment;
import com.skillfactory.platform.entity.Lesson;
import com.skillfactory.platform.entity.Submission;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.exception.ResourceNotFoundException;
import com.skillfactory.platform.repository.AssignmentRepository;
import com.skillfactory.platform.repository.LessonRepository;
import com.skillfactory.platform.repository.SubmissionRepository;
import com.skillfactory.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentService {

    private static final Logger logger = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    @Autowired
    public AssignmentService(AssignmentRepository assignmentRepository,
                             LessonRepository lessonRepository,
                             SubmissionRepository submissionRepository,
                             UserRepository userRepository) {
        this.assignmentRepository = assignmentRepository;
        this.lessonRepository = lessonRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Assignment createAssignment(Long lessonId, String title, String description,
                                       LocalDateTime dueDate, Integer maxScore) {
        logger.debug("Creating assignment: lessonId={}, title={}, maxScore={}", lessonId, title, maxScore);

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> {
                    logger.error("Lesson not found with id: {}", lessonId);
                    return new ResourceNotFoundException("Lesson not found");
                });

        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle(title);
        assignment.setDescription(description);
        assignment.setDueDate(dueDate);
        assignment.setMaxScore(maxScore != null ? maxScore : 100);

        Assignment savedAssignment = assignmentRepository.save(assignment);
        logger.info("Assignment created: assignmentId={}, lessonId={}, title={}",
                savedAssignment.getId(), lessonId, title);
        return savedAssignment;
    }

    @Transactional
    public Submission submitAssignment(Long assignmentId, Long studentId, String content, String filePath) {
        logger.debug("Submitting assignment: assignmentId={}, studentId={}", assignmentId, studentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> {
                    logger.error("Assignment not found with id: {}", assignmentId);
                    return new ResourceNotFoundException("Assignment not found");
                });

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("Student not found with id: {}", studentId);
                    return new ResourceNotFoundException("Student not found");
                });

        submissionRepository.findByStudentIdAndAssignmentId(studentId, assignmentId)
                .ifPresent(submission -> {
                    logger.warn("Assignment {} already submitted by student {}", assignmentId, studentId);
                    throw new RuntimeException("Assignment already submitted");
                });

        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(content);
        submission.setFilePath(filePath);
        submission.setSubmittedAt(LocalDateTime.now());

        Submission savedSubmission = submissionRepository.save(submission);
        logger.info("Assignment submitted: submissionId={}, assignmentId={}, studentId={}",
                savedSubmission.getId(), assignmentId, studentId);
        return savedSubmission;
    }

    @Transactional
    public Submission gradeSubmission(Long submissionId, Integer score, String feedback) {
        logger.debug("Grading submission: submissionId={}, score={}", submissionId, score);

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> {
                    logger.error("Submission not found with id: {}", submissionId);
                    return new ResourceNotFoundException("Submission not found");
                });

        submission.setScore(score);
        submission.setFeedback(feedback);

        Submission gradedSubmission = submissionRepository.save(submission);
        logger.info("Submission graded: submissionId={}, score={}, assignmentId={}",
                submissionId, score, submission.getAssignment().getId());
        return gradedSubmission;
    }

    public List<Submission> getSubmissionsByAssignment(Long assignmentId) {
        logger.debug("Getting submissions for assignment: {}", assignmentId);
        List<Submission> submissions = submissionRepository.findByAssignmentId(assignmentId);
        logger.debug("Found {} submissions for assignment {}", submissions.size(), assignmentId);
        return submissions;
    }

    public List<Submission> getSubmissionsByStudent(Long studentId) {
        logger.debug("Getting submissions for student: {}", studentId);
        List<Submission> submissions = submissionRepository.findByStudentId(studentId);
        logger.debug("Found {} submissions for student {}", submissions.size(), studentId);
        return submissions;
    }

    public Assignment getAssignmentById(Long assignmentId) {
        logger.debug("Getting assignment by id: {}", assignmentId);
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> {
                    logger.error("Assignment not found with id: {}", assignmentId);
                    return new ResourceNotFoundException("Assignment not found");
                });
    }
}
