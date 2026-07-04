package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.exceptions.BusinessException;
import com.elearning.models.dto.AddCourseRequest;
import com.elearning.models.dto.LearningPathRequest;
import com.elearning.models.entities.*;
import com.elearning.models.repositories.UserRepository;
import com.elearning.models.services.LearningPathService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class LearningPathController {

    private final LearningPathService learningPathService;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(401, "User not authenticated"));
    }

    private void checkAdminAccess(User user) {
        if (!"INSTRUCTOR".equalsIgnoreCase(user.getRole()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new BusinessException(403, "Bạn không có quyền thực hiện hành động này.");
        }
    }

    // 1. API Admin: Tạo lộ trình mới
    @PostMapping("/admin/learning-paths")
    public ResponseEntity<ApiResponse<LearningPath>> createLearningPath(@RequestBody LearningPathRequest request) {
        User user = getCurrentUser();
        checkAdminAccess(user);
        LearningPath path = learningPathService.createLearningPath(request.getName(), request.getDescription());
        return ResponseEntity.ok(ApiResponse.success(path, "Tạo lộ trình học tập thành công."));
    }

    // 2. API Admin: Thêm khóa học vào lộ trình với số bước/thứ tự học
    @PostMapping("/admin/learning-paths/{learningPathId}/courses")
    public ResponseEntity<ApiResponse<LearningPathCourse>> addCourseToLearningPath(
            @PathVariable Long learningPathId,
            @RequestBody AddCourseRequest request) {
        User user = getCurrentUser();
        checkAdminAccess(user);
        LearningPathCourse pathCourse = learningPathService.addCourseToLearningPath(
                learningPathId, request.getCourseId(), request.getStepNumber());
        return ResponseEntity.ok(ApiResponse.success(pathCourse, "Thêm khóa học vào lộ trình thành công."));
    }

    // 3. API Học viên: Đăng ký/Tham gia vào một lộ trình
    @PostMapping("/student/learning-paths/{learningPathId}/enroll")
    public ResponseEntity<ApiResponse<LearningPathEnrollment>> enrollInLearningPath(@PathVariable Long learningPathId) {
        User user = getCurrentUser();
        LearningPathEnrollment enrollment = learningPathService.enrollStudent(learningPathId, user);
        return ResponseEntity.ok(ApiResponse.success(enrollment, "Đăng ký lộ trình học tập thành công."));
    }

    // 4. API Học viên: Đánh dấu đã hoàn thành khóa học
    @PostMapping("/student/courses/{courseId}/complete")
    public ResponseEntity<ApiResponse<UserCourseCompletion>> completeCourse(@PathVariable Long courseId) {
        User user = getCurrentUser();
        UserCourseCompletion completion = learningPathService.completeCourse(courseId, user);
        return ResponseEntity.ok(ApiResponse.success(completion, "Đánh dấu hoàn thành khóa học thành công."));
    }

    // 5. API Cốt lõi (Học viên): Yêu cầu truy cập một khóa học trong lộ trình (Kiểm tra điều kiện học)
    @GetMapping("/student/learning-paths/{learningPathId}/courses/{courseId}/access")
    public ResponseEntity<ApiResponse<String>> accessCourse(
            @PathVariable Long learningPathId,
            @PathVariable Long courseId) {
        User user = getCurrentUser();
        learningPathService.accessCourseInLearningPath(learningPathId, courseId, user);
        return ResponseEntity.ok(ApiResponse.success("Access granted", "Học viên có quyền truy cập khóa học này."));
    }
}
