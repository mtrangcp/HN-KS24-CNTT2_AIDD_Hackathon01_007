# Thiết kế kỹ thuật ClinicQ

## Phân lớp

Vite chuyển tiếp `/api` tới Spring Boot. Controller giữ cấu trúc phản hồi của các API sẵn có và ánh xạ yêu cầu mới. Service áp dụng [đặc tả](specification.md) và quản lý transaction. JPA lưu MySQL. React dùng một mô-đun HTTP và tải lại dữ liệu sau mỗi thao tác ghi thành công.

## Hợp đồng HTTP

| API | Đầu vào | Thành công |
| --- | --- | --- |
| `GET /api/health` | — | `200 { ok, today }` |
| `GET /api/doctors` | — | `200 { doctors }` |
| `GET /api/appointments` | `status`, `patient`, `specialty` tuỳ chọn | `200 { appointments }` |
| `POST /api/appointments` | `doctorId`, `patientName`, `appointmentDate`, `startTime` | `201 { appointment }` |
| `POST /api/appointments/{id}/check-in` | `arrivalTime` | `200 { appointment }` |
| `POST /api/appointments/{id}/reschedule` | `newDate`, `newStartTime` | `200 { appointment, fee, history }` |
| `GET /api/appointments/{id}/history` | — | `200 { history }` |
| `POST /api/appointments/{id}/complete` | `serviceFee`, `discountCode` tuỳ chọn | `200 { appointment }` |
| `GET /api/reports/doctors` | `from`, `to` | `200 { from, to, doctors }` |

## Dữ liệu và giao dịch

Giữ bảng `doctors` và `appointments` từ bộ khởi tạo. JPA tạo bảng `reschedule_history` khi khởi động dựa trên entity, có khoá ngoại đến lịch hẹn. Ngày, giờ cũ/mới và phí được ghi cùng transaction cập nhật lịch.

Các thao tác trạng thái khoá dòng lịch. Đặt và đổi lịch cùng khoá dòng bác sĩ trước khi kiểm tra khung, để các yêu cầu đồng thời không cùng chiếm một khung. Báo cáo lấy các lịch theo ngày hẹn và tổng hợp theo ID bác sĩ, gồm bác sĩ không phát sinh lịch. Phép tính tiền dùng số nguyên và kiểu rộng cho giá trị trung gian.
