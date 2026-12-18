# ClinicQ – Hackathon 01, đề 07

Ứng dụng quản lý lịch khám dùng Spring Boot 3, MySQL 8 và React/Vite.

## Tài liệu

- [Quy ước agent](AGENTS.md)
- [Đặc tả và quyết định đến trễ](specification.md)
- [Thiết kế kỹ thuật và API](technical-design.md)
- [Kế hoạch triển khai và kiểm chứng](implementation-plan.md)
- [Phiếu nộp, bằng chứng và phản biện](submission.md)

## Khởi chạy trên Windows

1. Chuẩn bị Java 17, Node.js 18 trở lên và MySQL 8. Nếu chưa có dữ liệu, mở [init.sql](clinicq-booking/database/init.sql) trong MySQL Workbench để nạp 6 bác sĩ và 22 lịch. Script xoá `clinicq_db` trước khi nạp lại, nên chỉ chạy khi khởi tạo hoặc chủ động đặt lại và đã dừng backend.
2. Cấu hình thông tin đăng nhập tại `clinicq-booking/.env` trên máy. Giữ `CLINICQ_TODAY=2026-12-23`. Backend đọc cấu hình này từ thư mục `backend`.
3. Mở PowerShell tại starter-kit và chạy backend bằng Wrapper.

   ```powershell
   cd clinicq-booking/backend
   .\gradlew.bat bootRun
   ```

   Khi Gradle hoặc thư viện chưa có trong cache, Wrapper cần kết nối tới kho phụ thuộc được cấu hình sẵn. Kiểm tra backend tại [API health](http://localhost:8080/api/health).

4. Mở PowerShell khác tại starter-kit để chạy frontend.

   ```powershell
   cd clinicq-booking/frontend
   npm ci
   npm run dev
   ```

   Mở [ClinicQ](http://localhost:5173/). Chạy `npm run build` tại cùng thư mục để tạo bản build.

## Dữ liệu kiểm thử

Với các ca có ghi dữ liệu, dùng schema kiểm thử riêng trên MySQL, nạp bộ mẫu vào schema đó và đặt `DB_URL` trỏ tới nó trước khi khởi động backend. Để lặp một chuỗi ca đã đổi trạng thái hoặc lịch, bắt đầu lại với dữ liệu mẫu trong schema kiểm thử. Khi bàn giao, chạy backend với cơ sở dữ liệu mẫu `clinicq_db`. JPA tạo bảng lịch sử khi khởi động.
