# Kế hoạch triển khai ClinicQ

Đầu vào là [đặc tả](specification.md) và [thiết kế kỹ thuật](technical-design.md). Commit gốc là `6f89c4b`.

| Bước | Công việc | Điểm kiểm tra |
| --- | --- | --- |
| 1 | Xác nhận MySQL, Gradle Wrapper và Vite. Giữ bộ mã gốc trong commit đầu. | Health báo TODAY, 6 bác sĩ, 22 lịch. Tái hiện lỗi tìm chữ thường. |
| 2 | Sửa danh sách và thêm check-in trong service, controller, repository. | Lọc kết hợp, giờ hợp lệ, đúng 15 phút, quá 15 phút, sai ngày, sai trạng thái và ID thiếu. |
| 3 | Thêm đổi lịch và lưu lịch sử. | Kiểm tra mốc 0, 1–2, 3 ngày, khung giữ bởi bác sĩ, lịch huỷ, giới hạn hai lần và đọc lại lịch sử. |
| 4 | Thêm hoàn tất và báo cáo. | So sánh tổng tiền không mã, giảm dưới trần và chạm trần. Báo cáo gồm bác sĩ số 0 và đúng biên khoảng ngày. |
| 5 | Nối các biểu mẫu và báo cáo bằng React. | Thử thao tác trên trình duyệt, tải lại, kiểm tra Console và chạy `npm run build`. |
| 6 | Ghi kết quả và phản biện. Kiểm tra từng phần trước bàn giao. | `submission.md` có đầu vào và kết quả thật. Rà diff, xác nhận commit theo tiến độ, repo sạch và tệp bí mật bị ignore. |

Kiểm thử tích hợp dùng schema riêng và bộ dữ liệu mẫu từ `init.sql`. Sau các ca mẫu, chạy thêm một ca dùng bác sĩ và phí khác để đối chiếu khả năng chạy với dữ liệu ngoài mẫu.
