# TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS) - TÍNH NĂNG LỘ TRÌNH HỌC TẬP (LEARNING PATH)

Tài liệu này bao gồm phân tích nghiệp vụ, thiết kế cấu trúc dữ liệu mới và đặc tả thuật toán cho tính năng **Lộ trình học tập (Learning Path)** dựa trên Base Code hiện tại của dự án E-Learning.

---

## 1. Phân Tích Nghiệp Vụ (Business Logic Analysis)

Hệ thống hiện tại có các thực thể cơ bản bao gồm `User` (Học viên/Giảng viên) và `Course` (Khóa học). Khách hàng muốn xây dựng thêm tính năng **Lộ trình học tập (Learning Path)** với các quy tắc nghiệp vụ như sau:
1. **Quản trị viên (Admin)** có quyền tạo các Lộ trình học tập. Một Lộ trình chứa nhiều Khóa học.
2. Các Khóa học nằm trong một Lộ trình được sắp xếp theo thứ tự tuần tự (ví dụ: Bước 1, Bước 2, Bước 3,...).
3. **Học viên (Student)** đăng ký tham gia Lộ trình bắt buộc phải hoàn thành các bước học theo đúng thứ tự đã chỉ định.
4. **Kiểm tra điều kiện tiên quyết (Prerequisite Check):** Khi học viên muốn truy cập/học một Khóa học thuộc Bước $N$ ($N > 1$), hệ thống phải kiểm tra xem Học viên đó đã hoàn thành xong Khóa học ở Bước $N-1$ trước đó hay chưa.
   - Nếu *chưa* hoàn thành => Chặn xem và trả về thông báo lỗi chi tiết.
   - Nếu *đã* hoàn thành (hoặc đây là Bước 1) => Cho phép học viên truy cập vào bài học.

---

## 2. Thiết Kế Cấu Trúc Dữ Liệu Mới (Database Schema Design)

Dựa trên cấu trúc sẵn có (`User` và `Course`), chúng ta đề xuất bổ sung thêm các thực thể để quản lý Lộ trình học tập, thứ tự khóa học và trạng thái học tập của học viên.

### 2.1. Sơ đồ thực thể quan hệ (ERD Diagram)

```mermaid
erDiagram
    users ||--o{ learning_path_enrollments : "Đăng ký"
    users ||--o{ user_course_completions : "Trạng thái học"
    courses ||--o{ learning_path_courses : "Thuộc Lộ trình"
    courses ||--o{ user_course_completions : "Trạng thái học"
    learning_paths ||--o{ learning_path_courses : "Chứa các khóa học"
    learning_paths ||--o{ learning_path_enrollments : "Có người học"

    users {
        Long id PK
        String full_name
        String email
        String password
        String role "STUDENT, INSTRUCTOR"
    }

    courses {
        Long id PK
        String title
        String description
        Long instructor_id FK
    }

    learning_paths {
        Long id PK
        String name
        String description
        DateTime created_at
    }

    learning_path_courses {
        Long id PK
        Long learning_path_id FK
        Long course_id FK
        Integer step_number "Thứ tự học (1, 2, 3...)"
    }

    learning_path_enrollments {
        Long id PK
        Long user_id FK
        Long learning_path_id FK
        DateTime enrolled_at
    }

    user_course_completions {
        Long id PK
        Long user_id FK
        Long course_id FK
        String status "NOT_STARTED, IN_PROGRESS, COMPLETED"
        DateTime completed_at
    }
```

### 2.2. Tài liệu đặc tả các JPA Entity mới

#### 1. Thực thể `LearningPath`
Đại diện cho lộ trình học tập do Admin tạo ra.
```java
package com.elearning.models.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "learning_paths")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPath {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    private LocalDateTime createdAt;
}
```

#### 2. Thực thể `LearningPathCourse`
Bảng trung gian thể hiện mối quan hệ N-N giữa `LearningPath` và `Course`, đồng thời lưu trữ thuộc tính **`stepNumber` (Thứ tự trước sau)**.
```java
package com.elearning.models.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "learning_path_courses",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"learning_path_id", "course_id"}),
        @UniqueConstraint(columnNames = {"learning_path_id", "step_number"}) // Đảm bảo trong một Lộ trình không có 2 khóa học cùng thứ tự
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPathCourse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "learning_path_id", nullable = false)
    private LearningPath learningPath;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber; // Thứ tự (Ví dụ: Step 1, Step 2, ...)
}
```

#### 3. Thực thể `LearningPathEnrollment`
Theo dõi việc Học viên đăng ký học một Lộ trình.
```java
package com.elearning.models.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_path_enrollments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPathEnrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Học viên

    @ManyToOne
    @JoinColumn(name = "learning_path_id", nullable = false)
    private LearningPath learningPath; // Lộ trình đăng ký

    private LocalDateTime enrolledAt;
}
```

#### 4. Thực thể `UserCourseCompletion`
Lưu trữ **Trạng thái hoàn thành** của Học viên đối với từng Khóa học riêng biệt.
```java
package com.elearning.models.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "user_course_completions",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "course_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCourseCompletion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private String status; // NOT_STARTED, IN_PROGRESS, COMPLETED

    private LocalDateTime completedAt;
}
```

---

## 3. Đặc Tả Thuật Toán Kiểm Tra Điều Kiện Học (Check Prerequisites)

### 3.1. Mô tả luồng xử lý (Step-by-step Logic)

Khi Học viên yêu cầu truy cập Khóa học $C$ trong ngữ cảnh Lộ trình $LP$:
1. **Bước 1:** Xác thực thông tin đầu vào bao gồm: `userId` (id học viên), `learningPathId` (id lộ trình), `courseId` (id khóa học muốn truy cập).
2. **Bước 2:** Kiểm tra xem Học viên đã đăng ký tham gia Lộ trình học tập `learningPathId` chưa.
   - Nếu chưa tham gia => Trả về lỗi: *Học viên chưa đăng ký Lộ trình này*.
3. **Bước 3:** Lấy thứ tự (`stepNumber`) của Khóa học `courseId` trong Lộ trình `learningPathId`.
   - Nếu Khóa học không thuộc Lộ trình này => Trả về lỗi: *Khóa học không nằm trong Lộ trình học tập*.
4. **Bước 4:** Tìm khóa học đứng ngay trước nó trong lộ trình (Khóa học tiên quyết).
   - Truy vấn khóa học có `stepNumber` lớn nhất nhưng vẫn nhỏ hơn `stepNumber` hiện tại.
   - *Ví dụ:* Hiện tại là Step 3, khóa học trước tương ứng là Step 2.
5. **Bước 5:** Đánh giá khóa học tiên quyết:
   - **Trường hợp A:** Không có khóa học nào đứng trước (ví dụ đây là Step 1).
     - Cho phép học viên truy cập vào khóa học (Hợp lệ).
   - **Trường hợp B:** Tìm thấy khóa học trước đó (gọi là $C_{prev}$).
     - Truy vấn bảng `user_course_completions` với bộ khóa `(userId, C_prev.id)`.
     - Nếu không tìm thấy bản ghi, hoặc bản ghi trạng thái có `status != 'COMPLETED'` => **Chặn truy cập** và báo lỗi: *Học viên chưa hoàn thành khóa học tiên quyết ở bước trước*.
     - Nếu đã hoàn thành (`status == 'COMPLETED'`) => **Cho phép truy cập**.

---

### 3.2. Thuật toán mã giả (Pseudo-code)

```java
function checkPrerequisites(userId, learningPathId, courseId) {
    // 1. Kiểm tra đăng ký lộ trình
    enrollment = LearningPathEnrollmentRepository.findByUserIdAndLearningPathId(userId, learningPathId)
    if (enrollment == null) {
        throw new ForbiddenException("Bạn chưa đăng ký tham gia lộ trình học tập này.")
    }

    // 2. Xác định vị trí của khóa học hiện tại trong lộ trình
    currentPathCourse = LearningPathCourseRepository.findByLearningPathIdAndCourseId(learningPathId, courseId)
    if (currentPathCourse == null) {
        throw new NotFoundException("Khóa học không thuộc lộ trình học tập này.")
    }
    
    currentStep = currentPathCourse.getStepNumber()

    // 3. Truy vấn khóa học tiên quyết trực tiếp phía trước
    // Query: SELECT * FROM learning_path_courses WHERE learning_path_id = ? AND step_number < currentStep ORDER BY step_number DESC LIMIT 1
    previousPathCourse = LearningPathCourseRepository.findImmediatePreviousCourse(learningPathId, currentStep)

    // Nếu là khóa học đầu tiên (Ví dụ Step 1) -> Cho phép truy cập luôn
    if (previousPathCourse == null) {
        return true // Hợp lệ
    }

    // 4. Nếu có khóa học trước đó, kiểm tra trạng thái hoàn thành của học viên
    prevCourseId = previousPathCourse.getCourse().getId()
    completion = UserCourseCompletionRepository.findByUserIdAndCourseId(userId, prevCourseId)

    if (completion == null || completion.getStatus() != "COMPLETED") {
        prevCourseTitle = previousPathCourse.getCourse().getTitle()
        throw new ForbiddenException(
            "Bạn không thể truy cập khóa học này. Vui lòng hoàn thành khóa học tiên quyết: '" 
            + prevCourseTitle + "' (Bước " + previousPathCourse.getStepNumber() + ") trước."
        )
    }

    return true // Cho phép truy cập học
}
```

---

### 3.3. Đặc tả mã phản hồi lỗi (Error Response Format - 403 Forbidden)

Khi điều kiện tiền quyết bị vi phạm, API sẽ phản hồi dưới dạng:
* **HTTP Status Code:** `403 Forbidden`
* **JSON Body:**
```json
{
  "timestamp": "2026-07-04T12:00:00Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Bạn không thể truy cập khóa học này. Vui lòng hoàn thành khóa học tiên quyết: 'Java Core cơ bản' (Bước 1) trước.",
  "path": "/api/v1/student/learning-paths/1/courses/2/access"
}
```
