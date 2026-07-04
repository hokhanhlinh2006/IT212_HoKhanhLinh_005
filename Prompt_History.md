# Lịch Sử Các Câu Lệnh (Prompt History)

Tài liệu này ghi lại chi tiết toàn bộ các câu lệnh (prompts) mà người dùng (sinh viên) đã gửi cho AI trong quá trình làm bài, cùng với hình ảnh đính kèm, phản hồi và hành động tương ứng.

---

### **Câu lệnh 1**
* **Nội dung Prompt:**
  ```text
  https://github.com/tuan-binh/elearning_base.git Cài cho tôi dự án này về , và sau đó xóa hết git cũ trong dự án
  ```
* **Hành động & Phản hồi của AI:**
  * Thực hiện clone dự án từ GitHub về thư mục làm việc cục bộ `/Users/khanhly/Desktop/Thi_thu`.
  * Xóa bỏ lịch sử Git bằng cách xóa thư mục ẩn `.git` trong root dự án theo đúng yêu cầu.

---

### **Câu lệnh 2**
* **Nội dung Prompt:**
  ```text
  [Sao chép/Dán log lỗi JVM khi khởi chạy Spring Boot liên quan đến kết nối cơ sở dữ liệu MySQL và xung đột cổng 8080]
  ```
* **Hành động & Phản hồi của AI:**
  * Phân tích và phát hiện ra 2 lỗi lớn: 
    1. Lỗi không kết nối được MySQL vì đang sử dụng cổng `3307` trong `application.properties`.
    2. Lỗi cổng `8080` của ứng dụng đang bị chiếm dụng bởi một tiến trình nền khác.
  * Hướng dẫn giải phóng cổng `8080` (hoặc chuyển đổi cổng chạy) và kiểm tra lại trạng thái hoạt động của MySQL.

---

### **Câu lệnh 3 (Nhiệm vụ 1: Thiết kế SRS)**
* **Hình ảnh đính kèm trong Prompt:**
  ![Nhiệm vụ 1](./images/media__1783177034217.png)
* **Hành động & Phản hồi của AI:**
  * Phân tích cơ sở dữ liệu và yêu cầu nghiệp vụ về Lộ trình học tập (`Learning Path`).
  * Tạo tệp đặc tả [SRS.md](file:///Users/khanhly/Desktop/Thi_thu/SRS.md) ngay tại thư mục gốc của dự án.
  * Thiết kế sơ đồ quan hệ ERD thông qua ngôn ngữ Mermaid.
  * Mô tả chi tiết thuật toán mã giả (pseudo-code) cho logic kiểm tra điều kiện tiên quyết khi học viên truy cập khóa học.

---

### **Câu lệnh 4 (Nhiệm vụ 2: Lập trình tính năng)**
* **Nội dung Prompt:**
  ```text
  thưchj hiện cho tôi nhiệm vụ này
  ```
* **Hình ảnh đính kèm trong Prompt:**
  ![Nhiệm vụ 2 Tiêu đề](./images/media__1783177202842.png)
  ![Nhiệm vụ 2 Yêu cầu](./images/media__1783177261757.png)
* **Hành động & Phản hồi của AI:**
  * Xây dựng Kế hoạch Triển khai (`implementation_plan.md`) và Danh sách công việc (`task.md`).
  * Bổ sung trường `role` vào `RegisterRequest` cùng xử lý tại `AuthService` để hỗ trợ đăng ký tài khoản Giảng viên/Học viên khi test.
  * Tạo 4 JPA Entity: `LearningPath.java`, `LearningPathCourse.java`, `LearningPathEnrollment.java`, `UserCourseCompletion.java`.
  * Viết các JPA Repository tương ứng.
  * Hiện thực service `LearningPathService` chứa thuật toán chặn truy cập nếu học viên chưa hoàn thành khóa tương ứng trước đó (trả về mã lỗi 400).
  * Viết `LearningPathController` cung cấp các API Admin và Student.
  * Biên dịch chạy thử dự án đảm bảo không có lỗi syntax (`BUILD SUCCESSFUL`).
  * Tạo tài liệu hướng dẫn xác minh [walkthrough.md](file:///Users/khanhly/.gemini/antigravity/brain/ae3d2ddc-7d36-4312-8115-5d166df23df3/walkthrough.md).

---

### **Câu lệnh 5**
* **Nội dung Prompt:**
  ```text
  chỉ tôi cách test api bằng postman
  ```
* **Hành động & Phản hồi của AI:**
  * Viết tài liệu hướng dẫn từng bước thiết lập Postman: bao gồm phương thức URL, Headers (`Content-Type`, `Authorization: Bearer`), định dạng Body JSON.
  * Hướng dẫn cụ thể luồng test: tạo tài khoản giảng viên -> đăng nhập lấy token -> tạo lộ trình -> thêm khóa học step 1/step 2 -> tạo học viên -> học viên tham gia lộ trình -> gọi test API kiểm tra điều kiện (kỳ vọng trả về mã lỗi do chưa hoàn thành step 1) -> hoàn thành step 1 -> kiểm tra lại API (kỳ vọng truy cập thành công).

---

### **Câu lệnh 6 (Nhiệm vụ 3: Tối ưu và Xử lý ngoại lệ)**
* **Nội dung Prompt:**
  ```text
  tớ chạy dự án rồi , giờ là yêu cầu 2 nữa
  ```
* **Hình ảnh đính kèm trong Prompt:**
  ![Nhiệm vụ 3](./images/media__1783178127560.png)
* **Hành động & Phản hồi của AI:**
  * Thay đổi mã lỗi ném ra của tính năng chặn truy cập trong `LearningPathService.java` thành `403`.
  * Xác nhận Global Exception Handler (`GlobalExceptionHandler.java`) bắt đúng lỗi `BusinessException` này và chuyển trạng thái phản hồi HTTP của API thành `403 Forbidden` thay vì lỗi 500.
  * Cập nhật mã lỗi mới đồng bộ vào các tài liệu `SRS.md` và `walkthrough.md`.
  * Thực hiện biên dịch Gradle để kiểm tra độ ổn định mã nguồn.

---

### **Câu lệnh 7**
* **Nội dung Prompt:**
  ```text
  tạo cho tôi file  Prompt_History.md
  ```
* **Hành động & Phản hồi của AI:**
  * Tạo tệp `Prompt_History.md` trong thư mục gốc ghi nhận chi tiết lịch sử tương tác và các thay đổi trong từng nhiệm vụ.

---

### **Câu lệnh 8**
* **Nội dung Prompt:**
  ```text
  File Prompt_History.md (Quan trọng nhất): Chứa toàn bộ lịch sử các câu lệnh (Prompt) bạn đã tương tác với AI trong quá trình làm bài
  ```
* **Hành động & Phản hồi của AI:**
  * Tinh chỉnh tệp `Prompt_History.md` tập trung vào các câu lệnh thực tế mà sinh viên đã dùng trong phiên chat.

---

### **Câu lệnh 9**
* **Nội dung Prompt:**
  ```text
  cho tôi cả ảnh trong prompt trong # Lịch Sử Các Câu Lệnh (Prompt History)
  ```
* **Hành động & Phản hồi của AI:**
  * Sao chép các hình ảnh từ thư mục dữ liệu hội thoại sang thư mục cục bộ `./images/` của dự án để đảm bảo tính di động.
  * Cập nhật liên kết ảnh relative vào đúng các câu lệnh (Prompt 3, Prompt 4, và Prompt 6) trong tệp `Prompt_History.md`.
