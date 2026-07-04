package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.entities.*;
import com.elearning.models.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LearningPathService {

    private final LearningPathRepository learningPathRepository;
    private final LearningPathCourseRepository learningPathCourseRepository;
    private final LearningPathEnrollmentRepository learningPathEnrollmentRepository;
    private final UserCourseCompletionRepository userCourseCompletionRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public LearningPath createLearningPath(String name, String description) {
        LearningPath learningPath = LearningPath.builder()
                .name(name)
                .description(description)
                .createdAt(LocalDateTime.now())
                .build();
        return learningPathRepository.save(learningPath);
    }

    @Transactional
    public LearningPathCourse addCourseToLearningPath(Long learningPathId, Long courseId, Integer stepNumber) {
        LearningPath learningPath = learningPathRepository.findById(learningPathId)
                .orElseThrow(() -> new BusinessException(404, "Learning Path not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(404, "Course not found"));

        if (learningPathCourseRepository.existsByLearningPathIdAndStepNumber(learningPathId, stepNumber)) {
            throw new BusinessException(400, "Thứ tự bước này đã tồn tại trong lộ trình học tập.");
        }

        LearningPathCourse learningPathCourse = LearningPathCourse.builder()
                .learningPath(learningPath)
                .course(course)
                .stepNumber(stepNumber)
                .build();

        return learningPathCourseRepository.save(learningPathCourse);
    }

    @Transactional
    public LearningPathEnrollment enrollStudent(Long learningPathId, User student) {
        LearningPath learningPath = learningPathRepository.findById(learningPathId)
                .orElseThrow(() -> new BusinessException(404, "Learning Path not found"));

        Optional<LearningPathEnrollment> existingEnrollment = learningPathEnrollmentRepository
                .findByUserIdAndLearningPathId(student.getId(), learningPathId);

        if (existingEnrollment.isPresent()) {
            return existingEnrollment.get();
        }

        LearningPathEnrollment enrollment = LearningPathEnrollment.builder()
                .user(student)
                .learningPath(learningPath)
                .enrolledAt(LocalDateTime.now())
                .build();

        return learningPathEnrollmentRepository.save(enrollment);
    }

    @Transactional
    public UserCourseCompletion completeCourse(Long courseId, User student) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(404, "Course not found"));

        Optional<UserCourseCompletion> existingCompletion = userCourseCompletionRepository
                .findByUserIdAndCourseId(student.getId(), courseId);

        if (existingCompletion.isPresent()) {
            UserCourseCompletion completion = existingCompletion.get();
            completion.setStatus("COMPLETED");
            completion.setCompletedAt(LocalDateTime.now());
            return userCourseCompletionRepository.save(completion);
        }

        UserCourseCompletion completion = UserCourseCompletion.builder()
                .user(student)
                .course(course)
                .status("COMPLETED")
                .completedAt(LocalDateTime.now())
                .build();

        return userCourseCompletionRepository.save(completion);
    }

    public boolean accessCourseInLearningPath(Long learningPathId, Long courseId, User student) {
        // 1. Kiểm tra xem học viên đã đăng ký Lộ trình này chưa
        boolean enrolled = learningPathEnrollmentRepository.existsByUserIdAndLearningPathId(student.getId(), learningPathId);
        if (!enrolled) {
            throw new BusinessException(400, "Bạn chưa đăng ký tham gia lộ trình học tập này.");
        }

        // 2. Kiểm tra xem khóa học có thuộc lộ trình này không
        LearningPathCourse currentPathCourse = learningPathCourseRepository
                .findByLearningPathIdAndCourseId(learningPathId, courseId)
                .orElseThrow(() -> new BusinessException(404, "Khóa học không thuộc lộ trình học tập này."));

        // 3. Tìm khóa học ngay trước đó
        Optional<LearningPathCourse> previousPathCourseOpt = learningPathCourseRepository
                .findFirstByLearningPathIdAndStepNumberLessThanOrderByStepNumberDesc(learningPathId, currentPathCourse.getStepNumber());

        if (previousPathCourseOpt.isPresent()) {
            LearningPathCourse previousPathCourse = previousPathCourseOpt.get();
            // 4. Kiểm tra xem học viên đã hoàn thành khóa học trước đó chưa
            Optional<UserCourseCompletion> completionOpt = userCourseCompletionRepository
                    .findByUserIdAndCourseId(student.getId(), previousPathCourse.getCourse().getId());

            if (completionOpt.isEmpty() || !"COMPLETED".equals(completionOpt.get().getStatus())) {
                throw new BusinessException(403, "Bạn không thể truy cập khóa học này. Vui lòng hoàn thành khóa học tiên quyết: '" 
                        + previousPathCourse.getCourse().getTitle() + "' (Bước " + previousPathCourse.getStepNumber() + ") trước.");
            }
        }

        return true;
    }
}
