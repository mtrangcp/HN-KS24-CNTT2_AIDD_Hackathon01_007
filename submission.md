# PHIẾU NỘP BÀI – HACKATHON 01

- **Mã đề:** 07
- **Họ và tên:** Hà Thị Minh Trang
- **Lớp:** KS24-CNTT2
- **Link repository GitHub:** https://github.com/mtrangcp/HN-KS24-CNTT2_AIDD_Hackathon01_007
- **Hệ điều hành:** (Windows / macOS) Windows
- **Phiên bản Java, Node.js:** Java 17.0.16, Node.js 22.18.0


## 1. Tài liệu chuẩn bị trước khi giao việc cho agent (mục 4.5)

- [AGENTS.md](AGENTS.md) quy định cách làm việc với agent, kiểm tra đầu vào, kiểm thử và bảo vệ bí mật.
- [specification.md](specification.md) ghi đặc tả, ca biên và phạm vi. Mục [quyết định đến trễ](specification.md#quyết-định-về-trường-hợp-đến-trễ-quá-15-phút) quy định trả 409, giữ BOOKED, giữ nguyên giờ đến và phí, hướng dẫn lễ tân kiểm tra khung trống để đổi lịch.
- [technical-design.md](technical-design.md) ghi hợp đồng API, mô hình dữ liệu và transaction. [implementation-plan.md](implementation-plan.md) chia việc theo từng điểm kiểm tra. [README.md](README.md) hướng dẫn khởi chạy.
- Commit `6f89c4b` lưu starter-kit gốc. Commit `c24351c` lưu quy ước, đặc tả, thiết kế và kế hoạch trước khi sửa mã. Ca ghi chạy trên MySQL80 8.0.44, schema `clinicq_verification` nạp từ `init.sql` gốc với TODAY là `2026-12-23`. Các yêu cầu HTTP dưới đây gửi qua Vite ở cổng 5173, tiền tính bằng VND.

## 2. Bằng chứng chạy thật – mục 4.1

| Yêu cầu thực tế | Kết quả quan sát |
| --- | --- |
| Bản gốc, `GET /api/appointments?patient=nguyen`, `?patient=Nguyen`, `?patient=%20Nguyen` | Lần lượt 0, 3 và 0 kết quả. |
| Sau sửa, `GET /api/appointments?patient=nguyen`, rồi `?patient=%20NGUYEN%20` | Cả hai trả 200, ID 1, 8, 19. Tên toàn khoảng trắng trả đủ 22 lịch. |
| `GET /api/appointments?patient=%20NGUYEN%20&status=BOOKED&specialty=GENERAL` | 200, chỉ ID 1. `specialty=NEUROLOGY` và `status=DRAFT` trả 400. |
| `POST /api/appointments/1/check-in` với `{"arrivalTime":"07:55"}`, rồi #2 với `{"arrivalTime":"09:15"}` | Cả hai trả 200 và CHECKED_IN, lưu đúng giờ đến. #2 trễ đúng 15 phút. |
| Check-in #12 lúc 10:50, #4 khác ngày và #3 đã CHECKED_IN | Cả ba trả 409. Đọc lại #12 sau ca đến trễ thấy BOOKED, `arrivalTime=null`, phí đổi 0. |
| Check-in #12 với `10:70` hoặc không truyền giờ đến, check-in #9999 lúc 10:15 | Lần lượt 400, 400, 404. |
| Đặt `QA Baseline`, bác sĩ #1, ngày 2026-12-24, 08:00, rồi đặt lại cùng khung, và thử 12:00 | Lần lượt 201 với phí 150.000, 409 và 400. Khung của lịch CHECKED_IN và COMPLETED cũng trả 409. |
| 5 yêu cầu đặt trùng bác sĩ #6, 08:00 ngày 2027-01-05 đồng thời | Một yêu cầu 201, bốn yêu cầu 409. |

## 3. Bằng chứng chạy thật – mục 4.2

Các dòng đổi lịch gọi `POST /api/appointments/{id}/reschedule` với `newDate` và `newStartTime`.

| Đầu vào | Kết quả quan sát |
| --- | --- |
| #5 → 2026-12-28 10:00, #11 → 2026-12-31 09:00 | 200, phí 0 khi báo trước đúng 3 ngày và hơn 3 ngày. |
| #4 → 2026-12-27 09:00, rồi → 2027-01-01 09:00 | 200, lần đầu phí 35.000 từ 34.500, lần hai phí 0, tổng phí giữ 35.000, bộ đếm bằng 2. |
| #4 đổi lần ba → 2027-01-02 09:00 | 409, đã đạt giới hạn hai lần. |
| #5 → 2026-12-24 09:00 trước khi đổi #4, rồi thử đúng ngày giờ cũ của #5 | 409 vì #4 cùng bác sĩ giữ khung. Cặp ngày giờ cũ trả 400. |
| #6 → 2026-12-27 14:00, là khung của #7 CANCELLED | 200, phí 38.000 do báo trước 2 ngày. |
| #20 → 2026-12-30 14:30 từ ngày hẹn 2026-12-23 | 200, phí 96.000 tương ứng 30%. |
| #21 → 2027-01-06 16:30 | 200, chấp nhận đúng TODAY + 14, tăng bộ đếm từ 1 lên 2, giữ phí tích luỹ 35.000. |
| #12 đổi sang TODAY, 2027-01-07, 2026-02-30 hoặc 2026-12-24 lúc 09:15 | Từng trường hợp trả 400. |
| #10 đã quá ngày, #2 đã CHECKED_IN, ID #9999 | Lần lượt 409, 409, 404. |
| `GET /api/appointments/4/history` và SQL `SELECT … FROM reschedule_history WHERE appointment_id=4 ORDER BY id` | Cả hai có hai dòng 24/12 09:00 → 27/12 09:00 phí 35.000 và 27/12 09:00 → 01/01 09:00 phí 0, cùng ngày thực hiện 2026-12-23. |

## 4. Bằng chứng chạy thật – mục 4.3

| Đầu vào | Kết quả quan sát |
| --- | --- |
| `POST /api/appointments/1/complete` với `{"serviceFee":70000}` sau check-in | 200, COMPLETED, giảm 0, thu 220.000, ngày hoàn tất 2026-12-23. |
| #9, phí dịch vụ 150.000, `HEALTH10` | 200, giảm 34.000, thu 301.000. |
| #3, phí dịch vụ 400.000, `HEALTH10` | 200, giảm chạm trần 50.000, thu 550.000. |
| Thêm bác sĩ thử #7 và lịch #25, phí khám 215.000, phí đổi 35.000, hoàn tất với phí dịch vụ 120.000 và `HEALTH10` | 200, giảm 34.000, thu 336.000. Phí đổi không nằm trong cơ sở tính giảm. Lịch #27 có cùng các khoản và bỏ mã thu 370.000. |
| Phí dịch vụ `-1`, `"150000"`, `0.5`; mã `health10` hoặc ` HEALTH10` | Từng yêu cầu trả 400. |
| Hoàn tất #12 khi vẫn BOOKED và hoàn tất #9999 | Lần lượt 409 và 404. Check-in và đổi #1 sau COMPLETED đều trả 409. |
| `GET /api/reports/doctors?from=2026-12-05&to=2026-12-23` | 200. Theo ID 1–6, bộ `[hoàn tất, huỷ, doanh thu]` lần lượt là `[1,1,220000]`, `[3,0,760000]`, `[2,1,800000]`, `[1,0,580000]`, `[1,0,250000]`, `[1,0,368000]`. |
| Báo cáo 23/12 đến 23/12 | 200, đủ 6 bác sĩ ở lượt kiểm tra ban đầu. Bác sĩ #4, #5, #6 đều có ba chỉ số bằng 0. |
| Báo cáo 22/12 đến 22/12 sau khi hoàn tất #25 vào 23/12 | Bác sĩ #7 có 1 lượt và 336.000 vào ngày hẹn 22/12. |
| Báo cáo thiếu `to`, ngày 2026-02-31 hoặc `from` sau `to` | Từng ca trả 400. |

Trên Chrome, lọc tên có khoảng trắng và chọn chuyên khoa. Check-in #12 lúc 10:43 rồi hoàn tất với `HEALTH10`. Giao diện hiển thị giảm 15.000, thu 135.000. Báo cáo ngày 23/12 hiển thị bác sĩ #1 thu 355.000 sau khi cộng lượt này. Đổi #20 lần hai sang 31/12 lúc 14:30, phí lần này 0, tổng phí vẫn 96.000. Tải lại, mở lịch sử và thấy cả hai lần đổi. Tạo lịch thử #26 lúc 09:00 bằng biểu mẫu. Chrome DevTools hiển thị `No errors`. Truy vấn MySQL xác nhận dữ liệu lưu khớp giao diện.

## 5. Phản biện mã agent – mục 4.4

| STT | Đoạn mã lỗi | Hậu quả với dữ liệu mẫu | Cách sửa đúng |
| --- | --- | --- | --- |
| 1 | Dòng 354, `getRescheduleCount() > MAX_RESCHEDULE_COUNT` | #8 đã đổi đủ 2 lần vẫn được đổi lần thứ ba nếu chọn khung trống, ví dụ 2027-01-03 lúc 09:30. | Chặn bằng `>= 2` trong transaction và trả 409. |
| 2 | Dòng 358–360, truy vấn trùng khung chỉ theo bác sĩ, ngày, giờ | Đổi #6 sang 27/12 lúc 14:00 bị chặn vì #7, dù #7 đã CANCELLED. | Chỉ truy vấn các trạng thái giữ khung BOOKED, CHECKED_IN và COMPLETED. Thực hiện kiểm tra sau khi lấy khoá bác sĩ. |
| 3 | Dòng 367, phép chia nguyên `* percent / 100 / 1000 * 1000` | #4 báo trước một ngày, phí 34.500 bị cắt thành 34.000 thay vì làm tròn lên 35.000. | Tính với kiểu rộng, thêm đúng nửa nghìn trước khi lấy phần nghìn. Với tỷ lệ nguyên phần trăm, dùng `(base * percent + 50000) / 100000 * 1000`. |

## 6. Git, phạm vi và build – mục 4.5

Bộ kiểm tra chạy qua **61 ca HTTP**, sau đó thêm một ca hoàn tất có phí đổi và bỏ mã trên cùng schema kiểm thử. Gradle Wrapper 8.10.2 trả `BUILD SUCCESSFUL` cho `bootJar` với JDBC 8.3.0 có sẵn trong cache. Backend khởi động từ JAR và kết nối MySQL thành công. Sau kiểm tra, Vite đọc lại cơ sở dữ liệu bàn giao với 6 bác sĩ, 22 lịch và đúng ngày 2026-12-23.

```text
npm run build
vite v5.4.21 building for production...
✓ 32 modules transformed.
dist/index.html                   0.42 kB │ gzip:  0.29 kB
dist/assets/index-CGloPYyF.css     1.58 kB │ gzip:  0.71 kB
dist/assets/index-BCCWT2XL.js    152.41 kB │ gzip: 49.24 kB
✓ built in 817ms

git log --oneline (trước commit bàn giao)
5450261 feat: connect ClinicQ workflows and reports in React
da36c1c feat: complete visits and report revenue by doctor
6922c92 feat: reschedule appointments with fees and persistent history
7bd1e24 feat: fix appointment search and add check-in
c24351c docs: record ClinicQ requirements, design and plan
6f89c4b chore: record original ClinicQ starter kit

git diff --stat 6f89c4b 5450261
15 files changed, 741 insertions(+), 142 deletions(-)
```

Phạm vi các commit triển khai gồm mã Backend, React và tài liệu quy trình. `database/init.sql` và `sample-agent.diff` giữ nguyên. Git bỏ qua `.env`, thư mục build, cache Gradle và thư mục phụ thuộc frontend.
