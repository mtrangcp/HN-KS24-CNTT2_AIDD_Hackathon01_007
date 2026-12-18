# Quy ước dự án ClinicQ

- Dùng Java 17, Gradle Wrapper của dự án, MySQL 8 và React/Vite. Giữ các API sẵn có và mặc định `CLINICQ_TODAY=2026-12-23`.
- Tên mới dùng tiếng Anh. Backend kiểm tra dữ liệu và trả lỗi nghiệp vụ dạng JSON có trường `error`. Giá tính bằng VND và được kiểm tra bằng dữ liệu có phí khác nhau.
- Giữ nguyên `database/init.sql` và `sample-agent.diff`. Cơ sở dữ liệu khởi tạo bằng tệp SQL gốc phải chạy được với backend mới. Thực hiện ca ghi trên schema kiểm thử riêng.
- Dùng thông tin MySQL từ môi trường hoặc tệp `.env` của ứng dụng. Không in bí mật và không stage `.env`, thư mục build, cache, hoặc phụ thuộc.
- Hoàn thành đặc tả và kế hoạch trước khi sửa mã. Mỗi nhóm nghiệp vụ có bước kiểm tra và commit riêng. Chỉ ghi kết quả quan sát được vào `submission.md`. Chủ bài tự push và nộp.
