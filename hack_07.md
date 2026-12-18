## ĐÁNH GIÁ CHẤT LƯỢNG KỸ NĂNG AI-DRIVEN SOFTWARE DEVELOPMENT HACKATHON 01 [Đề bài số 07] THỜI GIAN: 150 phút

\*\***\*\*\*\*\*\***

## Yêu cầu chung

- Làm bài cá nhân trên Windows hoặc macOS.

- Công cụ: Java 17, MySQL 8, Node.js 18+, Agent, Git, trình duyệt web, tài khoản GitHub. Không cần cài Gradle: dùng gradlew có sẵn trong backend/ (lần chạy đầu cần Internet để tải Gradle và thư viện).

- Mức AI: AI-2. Được dùng Agent để làm bài. Bạn tự chọn cách viết quy ước, đặc tả, kế hoạch và cách giao việc cho agent, miễn đạt đủ yêu cầu và tiêu chí chấm bên dưới. Được dùng Phụ lục 1 và Phụ lục 2. Không sao chép bài của người khác.

- Nộp bài: đẩy toàn bộ mã nguồn và submission.md lên repository, sau đó nộp link repository GitHub vào bài thi trên hệ thống.

- Tệp .env chứa mật khẩu MySQL của bạn: sửa dòng DB_PASSWORD trong .env cho đúng máy của bạn. Không đưa tệp .env lên GitHub.

## 1. Bối cảnh

Phòng khám ClinicQ dùng ứng dụng nội bộ clinicq-booking để quản lý lịch khám của bệnh nhân. Ứng dụng gồm Backend Java 17 + Spring Boot 3 + MySQL (cổng 8080) và Frontend React + Vite (cổng 5173).

Ứng dụng mới làm xong phần xem danh sách bác sĩ, xem và lọc lịch khám, đặt lịch. Lễ tân đã báo một số lỗi. Bạn tiếp nhận dự án và dùng agent trong Agent để sửa lỗi và làm tiếp các chức năng còn thiếu.

## 2. Mục tiêu

- Viết quy ước dự án, đặc tả và kế hoạch trước khi giao việc cho agent.

- Giao việc cho agent theo từng bước nhỏ, tự kiểm chứng kết quả bằng cách chạy thật.

- Sửa lỗi có sẵn và hoàn thành 3 nhóm chức năng nghiệp vụ trên cả Backend, MySQL và giao diện React.

- Tự quyết định một quy tắc nghiệp vụ mà đề chưa quy định, ghi vào đặc tả và làm đúng như đã ghi.

- Đọc một đoạn mã do agent sinh ra và chỉ ra lỗi trước khi đưa vào dự án.

- Giữ kho mã sạch: commit theo tiến độ, không đưa bí mật hay thư mục build lên GitHub.

## 3. Tài liệu phát kèm

Tải tài nguyên của đề (tệp starter-kit.zip) tại link sau, bấm vào là tải về: https://drive.google.com/uc?export=download&id=19YoW8TKb3QKpsug7Ab97MM [URL 🔗](https://drive.google.com/uc?export=download&id=19YoW8TKb3QKpsug7Ab97MMVQ9AKYND8R)

[VQ9AKYND8R](https://drive.google.com/uc?export=download&id=19YoW8TKb3QKpsug7Ab97MMVQ9AKYND8R)

Giải nén starter-kit.zip, bạn có:

## Đã có sẵn:

- GET /api/doctors: danh sách bác sĩ.

- GET /api/appointments: danh sách lịch khám sắp xếp tăng dần theo id, lọc theo status và tìm theo tên bệnh nhân patient (đang có lỗi, xem mục 4.1).

- POST /api/appointments: đặt lịch (kiểm tra dữ liệu, lấy phí khám của bác sĩ, chặn trùng khung giờ của bác sĩ).

- Giao diện React: bảng danh sách, ô chọn trạng thái, ô tìm tên, biểu mẫu đặt lịch.

- Bảng appointments đã có đủ cột: reschedule_count, reschedule_fee, arrival_time, service_fee, discount_code, discount_amount, total_amount, completed_date. Bảng lưu lịch sử đổi lịch do bạn tự thiết kế.

## Quy ước nền của hệ thống:

- Ngày hiện tại của hệ thống là TODAY = 2026-12-23 (đọc từ CLINICQ_TODAY trong .env). Không sửa giá trị này.

- Khung giờ khám: mỗi lượt khám dài 30 phút. Giờ bắt đầu có phút là 00 hoặc 30. Buổi sáng bắt đầu từ 08:00 đến 11:30, buổi chiều bắt đầu từ 13:30 đến 16:30. VD 12:00, 13:00, 09:15, 17:00 không phải khung giờ hợp lệ.

- Trùng khung giờ: một bác sĩ không được có hai lịch cùng ngày, cùng giờ bắt đầu. Lịch BOOKED (đã đặt), CHECKED_IN (đã đến), COMPLETED (khám xong) giữ khung giờ. Lịch CANCELLED (đã huỷ) không giữ.

- Phí khám consultationFee của lịch lấy theo phí khám của bác sĩ lúc đặt. Tiền là số nguyên VND.

- Làm tròn đến nghìn đồng: phần lẻ từ 500 đồng trở lên thì làm tròn lên, dưới 500 đồng thì bỏ (VD 34.500 → 35.000; 32.250 → 32.000).

- Lỗi trả về dạng { "error": "..." } với mã 400 (dữ liệu sai), 404 (không tìm thấy), 409 (vi phạm trạng thái hoặc quy tắc).

- Mọi tên tệp, lớp, biến, hàm, bảng, cột mới đặt bằng tiếng Anh có nghĩa.

## Bác sĩ trong init.sql (tiền tính bằng VND):

| ID  | Bác sĩ         | Chuyên khoa | Phí khám |
| --- | -------------- | ----------- | -------- |
| 1   | Nguyen Thi Lan | GENERAL     | 150.000  |
| 2   | Tran Van Hung  | GENERAL     | 185.000  |
| 3   | Le Minh Tuan   | PEDIATRICS  | 200.000  |
| 4   | Pham Thu Trang | PEDIATRICS  | 230.000  |
| 5   | Hoang Duc Minh | DERMATOLOGY | 250.000  |
| 6   | Vo Ngoc Anh    | DERMATOLOGY | 320.000  |

## Lịch khám trong init.sql:

Mỗi lần chạy init.sql sẽ xoá toàn bộ CSDL clinicq_db (kể cả bảng bạn tự tạo) rồi nạp lại dữ liệu này. Dừng Backend trước khi chạy, chạy xong thì bật lại Backend.

|     | ID Bác sĩ | Bệnh nhân       | Ngày hẹn   |       |     | Giờ Phí khám Trạng thái Ghi chú |     |
| --- | --------- | --------------- | ---------- | ----- | --- | ------------------------------- | --- |
| 1   |           | 1 Nguyen Van An | 2026-12-23 | 08:00 |     | 150.000 BOOKED                  |     |
| 2   | 2         | Tran Thi Bich   | 2026-12-23 | 09:00 |     | 185.000 BOOKED                  |     |
| 3   | 3         | Le Hoang Nam    | 2026-12-23 | 08:30 |     | 200.000 CHECKED_I N             | (1) |
| 4   | 4         | Pham Minh Chau  | 2026-12-24 | 09:00 |     | 230.000 BOOKED                  |     |
| 5   |           | 4 Do Thanh Tam  | 2026-12-26 | 10:00 |     | 230.000 BOOKED                  |     |
| 6   |           | 5 Vu Ngoc Mai   | 2026-12-25 | 14:00 |     | 250.000 BOOKED                  |     |
| 7   | 5         | Bui Quang Huy   | 2026-12-27 | 14:00 |     | 250.000 CANCELLED               |     |
| 8   |           | 6 Nguyen Thu Ha | 2026-12-28 | 15:00 |     | 320.000 BOOKED                  | (2) |
| 9   |           | 2 Hoang Gia Bao | 2026-12-23 | 13:30 |     | 185.000 CHECKED_I N             | (3) |
| 10  |           | 1 Dang Thu Thao | 2026-12-20 | 09:00 |     | 150.000 BOOKED                  |     |
| 11  |           | 3 Ngo Minh Khoa | 2026-12-29 | 08:00 |     | 200.000 BOOKED                  |     |
| 12  | 1         | Ly Thanh Tung   | 2026-12-23 | 10:30 |     | 150.000 BOOKED                  |     |
| 13  | 5         | Phan Thi Hoa    | 2026-12-10 | 09:00 |     | 250.000 COMPLETED (4)           |     |
| 14  | 2         | Trinh Van Duc   | 2026-12-12 | 10:00 |     | 185.000 COMPLETED (5)           |     |
| 15  |           | 3 Mai Anh Thu   | 2026-12-15 | 08:30 |     | 200.000 CANCELLED               |     |
| 16  | 4         | Cao Bao Ngoc    | 2026-12-16 | 14:30 |     | 230.000 COMPLETED (6)           |     |

|     | ID Bác sĩ | Bệnh nhân         | Ngày hẹn   |       |     | Giờ Phí khám Trạng thái Ghi chú |     |
| --- | --------- | ----------------- | ---------- | ----- | --- | ------------------------------- | --- |
| 17  |           | 6 Kieu Minh Duc   | 2026-12-18 | 15:30 |     | 320.000 COMPLETED (7)           |     |
| 18  | 1         | Ta Thi Nhung      | 2026-12-19 | 08:00 |     | 150.000 CANCELLED               |     |
| 19  |           | 3 Nguyen Duc Long | 2026-12-22 | 09:30 |     | 200.000 COMPLETED (8)           |     |
| 20  | 6         | Lam Gia Han       | 2026-12-23 | 16:00 |     | 320.000 BOOKED                  |     |
| 21  | 4         | Tran Quoc Viet    | 2026-12-30 | 13:30 |     | 230.000 BOOKED                  | (9) |
| 22  |           | 2 Duong My Linh   | 2026-12-05 | 11:00 |     | 185.000 COMPLETED (10)          |     |

Ghi chú: Lịch COMPLETED có ngày hoàn tất bằng ngày hẹn. (1) đến lúc 08:20. (2) đã đổi lịch 2 lần, tổng phí đổi lịch 48.000. (3) đến lúc 13:25. (4) đến lúc 08:50, phí dịch vụ 0, không mã giảm giá, tổng thu 250.000. (5) đến lúc 09:55, phí dịch vụ 120.000, mã HEALTH10 giảm 31.000, tổng thu 274.000. (6) đến lúc 14:30, phí dịch vụ 400.000, mã HEALTH10 giảm 50.000, tổng thu 580.000. (7) đã đổi lịch 1 lần, tổng phí đổi lịch 48.000; đến lúc 15:20, phí dịch vụ 0, không mã giảm giá, tổng thu 368.000. (8) đến lúc 09:20, phí dịch vụ 50.000, không mã giảm giá, tổng thu 250.000. (9) đã đổi lịch 1 lần, tổng phí đổi lịch 35.000. (10) đến lúc 10:50, phí dịch vụ 0, không mã giảm giá, tổng thu 185.000.

## 4. Yêu cầu nghiệp vụ

Bạn tự thiết kế đường dẫn API, bảng lịch sử và giao diện. Làm cả Backend, MySQL và React cho từng mục. Không làm hỏng các chức năng đã có sẵn.

Cách chấm phần sản phẩm: giảng viên chạy mã của bạn trên một bộ dữ liệu khác init.sql (cùng cấu trúc bảng, khác bác sĩ, bệnh nhân, ngày, giờ và số tiền). Mã chỉ đúng với dữ liệu mẫu (viết cứng id, ngày, giờ, số tiền) sẽ không được điểm ở ý đó.

## 4.1. Sửa lỗi tìm tên, lọc theo chuyên khoa và check-in

- Lỗi lễ tân báo: tìm nguyen không ra lịch nào, dù có bệnh nhân Nguyen Van An (#1). Gõ thừa dấu cách ở đầu như Nguyen cũng không ra. Sửa để tìm tên không phân biệt chữ hoa, chữ thường và bỏ khoảng trắng ở hai đầu từ khoá. VD nguyen, Nguyen, NGUYEN đều ra #1, #8, #19. Từ khoá rỗng hoặc chỉ có dấu cách thì không lọc. Tên trong dữ liệu viết không dấu.

- Lọc theo chuyên khoa: GENERAL, PEDIATRICS hoặc DERMATOLOGY (chuyên khoa của bác sĩ), dùng được cùng lúc với lọc trạng thái và tìm tên. Chuyên khoa không hợp lệ → 400. Thêm ô chọn chuyên khoa trên giao diện.

- Check-in (bệnh nhân đến phòng khám): chuyển lịch từ BOOKED sang CHECKED_IN.

- Đầu vào là giờ đến arrivalTime dạng HH:mm (VD 07:55). Thiếu hoặc sai dạng → 400.

- Chỉ check-in được lịch BOOKED. Trạng thái khác → 409. Lịch không tồn tại → 404.

- Chỉ check-in đúng ngày hẹn (appointmentDate = TODAY). Khác ngày → 409.

- Đến sớm, đúng giờ hoặc trễ không quá 15 phút → check-in được, lưu giờ đến. VD #1 hẹn 08:00, đến 07:55 → được. #2 hẹn 09:00, đến 09:15 (trễ đúng 15 phút) → vẫn được.

- Trễ quá 15 phút: xem quy tắc bạn tự quyết ở mục 4.3.

- Có nút Check-in trên giao diện, cho nhập giờ đến.

## 4.2. Đổi lịch khám có tính phí và lưu lịch sử

- Đầu vào: ngày mới newDate và giờ bắt đầu mới newStartTime. Bác sĩ và phí khám giữ nguyên.

- Trạng thái: chỉ đổi được lịch BOOKED. Lịch CHECKED_IN, COMPLETED hoặc CANCELLED → 409. Lịch không tồn tại → 404.

- Lịch đã qua: ngày hẹn hiện tại trước TODAY → 409. Lịch hẹn đúng hôm nay vẫn đổi được.

- Ngày mới: đúng định dạng YYYY-MM-DD, là ngày có thật, sau TODAY và không quá 14 ngày sau TODAY (tức từ 2026-12-24 đến hết 2027-01-06). Sai → 400.

- Giờ mới: phải là khung giờ hợp lệ ở mục 3. Sai → 400. Ngày và giờ mới giống hệt ngày và giờ hiện tại → 400.

- Số lần đổi: mỗi lịch đổi tối đa 2 lần. Đổi thêm → 409.

- Trùng khung giờ: ngày và giờ mới không được trùng lịch khác đang giữ khung giờ của cùng bác sĩ (quy tắc ở mục 3) → 409. VD đổi #5 sang 2026-12-24 lúc 09:00 (giờ của #4, cùng bác sĩ 4) → 409. Đổi #6 sang 2026-12-27 lúc 14:00 (giờ của #7 đã huỷ) thì được.

- Phí đổi lịch (tính riêng cho mỗi lần, trên phí khám):

- Số ngày báo trước = ngày hẹn cũ − TODAY (VD lịch ngày 12-25, đổi hôm nay 12-23 là báo trước 2 ngày).

- Báo trước từ 3 ngày trở lên: 0% (miễn phí).

- Báo trước 1 hoặc 2 ngày: 15%.

- Đổi đúng ngày hẹn (báo trước 0 ngày): 30%.

- Làm tròn đến nghìn đồng. VD đổi #4 (phí khám 230.000, hẹn 12-24, báo trước 1 ngày): 15% × 230.000 = 34.500 → phí 35.000.

## Khi đổi thành công:

- Cập nhật ngày hẹn và giờ bắt đầu, tăng số lần đổi, cộng phí vào rescheduleFee.

- Lưu mỗi lần đổi vào MySQL: ngày và giờ cũ, ngày và giờ mới, phí, ngày thực hiện.

- Phản hồi gồm lịch đã cập nhật, fee của lần này và danh sách lịch sử history.

- Có nút Đổi lịch và chỗ xem lịch sử đổi lịch của từng lịch khám trên giao diện. Tải lại trang, lịch sử vẫn còn.

## 4.3. Hoàn tất khám, mã giảm giá và báo cáo theo bác sĩ

## • Hoàn tất khám:

- Chỉ hoàn tất được lịch CHECKED_IN. Trạng thái khác → 409. Lịch không tồn tại → 404.

- Phí dịch vụ serviceFee (xét nghiệm, thủ thuật) không bắt buộc, là số nguyên ≥ 0, không nhập → 0. Âm hoặc không phải số → 400.

- Mã giảm giá discountCode không bắt buộc. Không gửi hoặc để rỗng → không giảm. Phòng khám chỉ có một mã HEALTH10: giảm 10%, giảm tối đa (trần) 50.000.

- Mã phải viết đúng HEALTH10: phân biệt chữ hoa, chữ thường, không tự bỏ dấu cách. Mã khác (VD health10, VIP50) → 400.

- Số tiền giảm = 10% × (phí khám + phí dịch vụ), làm tròn đến nghìn đồng, sau đó không vượt quá 50.000. Phí đổi lịch không được giảm.

- Tổng thu totalAmount = phí khám + phí đổi lịch + phí dịch vụ − số tiền giảm.

- VD hoàn tất #9 (phí khám 185.000), phí dịch vụ 150.000, mã HEALTH10: giảm 10% × 335.000 = 33.500 → 34.000; tổng thu = 185.000 + 0 + 150.000 − 34.000 = 301.000.

- VD hoàn tất #3 (phí khám 200.000), phí dịch vụ 400.000, mã HEALTH10: 10% × 600.000 = 60.000, vượt trần nên chỉ giảm 50.000; tổng thu = 550.000.

- Lưu serviceFee, discountCode, discountAmount, totalAmount, đổi trạng thái thành COMPLETED, ghi completed_date = TODAY.

- Phản hồi là lịch đã cập nhật (gồm trạng thái và các số tiền trên).

- Sau khi COMPLETED, check-in hoặc đổi lịch đó → 409.

- Quy tắc bạn tự quyết: đề không quy định trường hợp bệnh nhân đến trễ quá 15 phút so với giờ hẹn khi check-in (VD #12 hẹn 10:30, đến 10:50). Trong đặc tả, ghi câu hỏi, quyết định của bạn (có cho check-in không, lịch chuyển sang trạng thái nào, có tính phí không, lễ tân làm gì tiếp), lý do và một ca kiểm. Mã phải chạy đúng như đặc tả đã ghi.

- Báo cáo theo bác sĩ từ ngày from đến ngày to (gồm hai đầu; thiếu ngày, ngày sai hoặc from sau to → 400):

- Tính các lịch có ngày hẹn trong khoảng, nhóm theo bác sĩ.

- Hiện đủ mọi bác sĩ theo id tăng dần. Bác sĩ không có lịch nào thì các số bằng 0. Không xếp hạng.

- Mỗi bác sĩ: số lượt khám xong (lịch COMPLETED), số lịch bị huỷ (lịch CANCELLED), doanh thu = tổng totalAmount của các lịch COMPLETED. Lịch BOOKED, CHECKED_IN không tính vào số nào.

- Xem được báo cáo trên giao diện.

## 4.4. Phản biện mã do agent sinh ra

Mở sample-agent.diff (không sửa tệp này). Đây là đoạn mã một coding agent viết cho mục 4.1 và 4.2. Đoạn mã có đúng 3 lỗi làm sai quy tắc nghiệp vụ ở mục 3 và mục 4.

Ghi vào bảng ở mục 5 của submission.md, mỗi lỗi một dòng: đoạn mã lỗi, hậu quả khi chạy thật (nêu một ví dụ bằng dữ liệu mẫu), cách sửa đúng.

## 4.5. Quy trình làm việc với AI và bàn giao

- Trước khi giao việc cho agent: trong repository có tệp quy ước dự án cho agent (cụ thể, kiểm chứng được), tài liệu đặc tả nêu rõ trường hợp biên, phạm vi không làm và quy tắc bạn tự quyết ở mục 4.3, và kế hoạch chia việc thành từng bước có cách kiểm.

- Bằng chứng chạy thật: ghi đầu vào và kết quả chạy thật vào submission.md, gồm ca thành công và ca lỗi của mục 4.1, 4.2, 4.3. Không chép lời báo cáo của agent thay cho kết quả chạy.

- Git: commit đầu tiên là starter-kit chưa sửa. Sau đó có ít nhất 3 commit theo tiến độ. Ghi kết quả git diff --stat để cho thấy không sửa lan ra ngoài phạm vi. npm run build ở frontend/ chạy không lỗi. git status sạch. Không commit .env, backend/build/, backend/.gradle/, frontend/node_modules/.

## 5. Thang điểm (100 điểm)

| STT | Hạng mục                                       | Mô tả chi tiết                                                                                                                                                                                                                                                                                                                                                                                                           | Điểm |
| --- | ---------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---- |
| A   | SẢN PHẨM (Backend + MySQL + React)             |                                                                                                                                                                                                                                                                                                                                                                                                                          | 55   |
| 1   | 4.1. Tìm tên, lọc theo chuyên khoa và check-in | Tìm tên không phân biệt hoa thường, bỏ khoảng trắng hai đầu, kết hợp được với lọc trạng thái (2đ); lọc chuyên khoa đúng, kết hợp được với lọc trạng thái, chuyên khoa sai → 400 (2đ); check-in lịch BOOKED đúng ngày hẹn, kể cả khi trễ đúng 15 phút (2đ); chặn sai trạng thái, khác ngày hẹn → 409, không tồn tại → 404, giờ đến sai → 400 (2đ); ô chọn chuyên khoa và nút Check-in có nhập giờ đến trên giao diện (2đ) | 10   |

| STT | Hạng mục                              | Mô tả chi tiết                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | Điểm |
| --- | ------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---- |
| 2   | 4.2. Đổi lịch và lịch sử              | Phí đúng khi báo trước từ 3 ngày trở lên và khi báo trước 1–2 ngày, kể cả làm tròn (3đ); phí đúng khi báo trước đúng 3 ngày và khi đổi đúng ngày hẹn (3đ); chặn trùng khung giờ của bác sĩ, lịch đã huỷ không giữ khung giờ (3đ); chặn quá 2 lần → 409, lần đổi thứ 2 vẫn được (3đ); chặn sai trạng thái, lịch đã qua → 409, không tồn tại → 404, ngày mới sai, không sau TODAY hoặc quá 14 ngày, giờ mới sai → 400 (3đ); lịch sử lưu trong MySQL (1,5đ) và xem được trên giao diện (1,5đ)                                                                      | 18   |
| 3   | 4.3. Hoàn tất khám và báo cáo         | Tổng thu đúng khi không có mã: gồm phí khám, phí đổi lịch, phí dịch vụ (2đ); mã giảm dưới trần đúng, không giảm trên phí đổi lịch (2đ); mã giảm chạm trần (2đ); phí dịch vụ hoặc mã sai → 400, sai trạng thái → 409, không tồn tại → 404 (2đ); không check-in, không đổi lịch được sau COMPLETED (1đ); đến trễ quá 15 phút: đặc tả ghi rõ câu hỏi, quyết định, lý do và mã chạy đúng như vậy (2đ); báo cáo đúng số lượt khám xong, số lịch huỷ của từng bác sĩ (1,5đ) và doanh thu (1,5đ); tham số báo cáo sai → 400 (1đ); báo cáo hiển thị trên giao diện (2đ) | 17   |
|     | 4 Ghép nối và chạy                    | Làm trọn các thao tác 4.1–4.3 trên giao diện, tải lại trang dữ liệu vẫn còn (4đ); npm run build không lỗi, không lỗi đỏ trên Console (2đ); chức năng có sẵn (đặt lịch, chặn trùng khung giờ, lọc trạng thái) vẫn đúng (2đ); Backend chạy được bằng gradlew với init.sql gốc (2đ)                                                                                                                                                                                                                                                                                | 10   |
| B   | PHẢN BIỆN MÃ AGENT                    |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | 15   |
| 5   | 4.4. Ba lỗi trong sample-agent.diff   | Mỗi lỗi 5đ: chỉ đúng đoạn mã lỗi (2đ) + hậu quả đúng, có ví dụ (1,5đ) + cách sửa đúng (1,5đ)                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | 15   |
| C   | QUY TRÌNH AI- DRIVEN, BẰNG CHỨNG, GIT |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | 30   |
|     | 6 Chuẩn bị trước khi giao việc        | Quy ước dự án cụ thể, kiểm chứng được (3đ); đặc tả có trường hợp biên và phạm vi không làm (4đ); kế hoạch chia bước, mỗi bước có cách kiểm (3đ)                                                                                                                                                                                                                                                                                                                                                                                                                 | 10   |
|     |                                       | 7 Bằng chứng chạy thật Bằng chứng ca thành công và ca lỗi của 4.1 (3đ), 4.2 (3đ), 4.3 (3đ); kết quả git diff --stat và nhận xét phạm vi sửa (3đ)                                                                                                                                                                                                                                                                                                                                                                                                                | 12   |
|     |                                       | 8 Git và an toàn kho mã Commit đầu là starter-kit chưa sửa, ≥ 3 commit theo tiến độ (4đ); git status sạch, không commit .env, thư mục build, node_modules (4đ)                                                                                                                                                                                                                                                                                                                                                                                                  | 8    |
|     | Tổng cộng                             |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | 100  |

## Nguyên tắc chấm:

- Ý từ 1 điểm trở lên chấm 3 mức: đạt đủ / 50% / không đạt. Ý 0,5 điểm: đạt hoặc không.

- Chấm theo cách làm của sinh viên: tên API, tên bảng, tên tệp tài liệu, bố cục giao diện khác lời giải mẫu vẫn được điểm tối đa nếu đúng quy tắc nghiệp vụ.

- Phần sản phẩm được chấm lại trên bộ dữ liệu khác init.sql (xem đầu mục 4).

- Một lỗi chỉ trừ một lần, không trừ lặp ở hạng mục khác.

- Bằng chứng giả: giảng viên chạy lại một số ca trên mã nộp với init.sql gốc. Kết quả ghi trong submission.md mà mã nộp không thể tạo ra → 0 điểm mục 7. Số id hoặc dữ liệu khác đi do bạn đã thử nhiều lần thì không tính là giả.

- Đưa .env lên GitHub → 0 điểm ý "không commit" (4đ) của mục 8.

Lưu ý: bài giống nhau bất thường giữa hai sinh viên (cùng mã, cùng bằng chứng) bị xử lý theo quy chế thi. Giảng viên có thể hỏi trực tiếp 2–3 câu về mã và đặc tả bạn đã nộp.

## PHỤ LỤC 1. Lệnh thường dùng

| Công dụng                                       | Windows (PowerShell)                                                                                                                              | macOS (Terminal)                                                                                                                     |
| ----------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------ |
| Nạp lại CSDL mẫu (chạy trong clinicq- booking/) | Get-Content database/init.sql                                                                                                                     | mysql -u root -p                                                                                                                     | mysql -u root -p < database/init.sql |
| Chạy Backend (trong backend/)                   | .\gradlew.bat bootRun                                                                                                                             | ./gradlew bootRun                                                                                                                    |
| Chạy Frontend (trong frontend/)                 | npm install rồi npm run dev                                                                                                                       | npm install rồi npm run dev                                                                                                          |
| Build Frontend                                  | npm run build                                                                                                                                     | npm run build                                                                                                                        |
| Gọi thử API                                     | curl.exe -X POST http://localhost:8080/api/... -H "Content-Type: application/json" -d '{\"newDate\":\"2026-12- 28\",\"newStartTime\":\"09:00 \"}' | curl -X POST http://localhost:8080/api/... -H "Content-Type: application/json" -d '{"newDate":"2026-12- 28","newStartTime":"09:00"}' |
| Xem lịch sử, tóm tắt thay đổi                   | git log --oneline, git diff -- stat                                                                                                               | git log --oneline, git diff -- stat                                                                                                  |

Các lệnh trên chỉ minh hoạ cú pháp. Đường dẫn API trong ví dụ là của bạn tự đặt.

## PHỤ LỤC 2. Xử lý lỗi môi trường

## 1. Backend báo Access denied for user 'root' hoặc Unknown database 'clinicq_db'

- Bước 1: Mở clinicq-booking/.env, sửa DB_PASSWORD thành mật khẩu MySQL trên máy bạn. Lưu tệp.

- Bước 2: Nạp CSDL mẫu bằng lệnh ở Phụ lục 1.

- Bước 3: Chạy lại Backend từ thư mục backend/.

## 2. Báo cổng 8080 hoặc 5173 đang bị dùng

- Bước 1: Tìm cửa sổ Terminal đang chạy Backend/Frontend cũ, bấm Ctrl + C để dừng.

- Bước 2: Nếu không tìm thấy, tìm tiến trình giữ cổng:

- Windows: netstat -ano | findstr :8080 rồi taskkill /PID <số PID> /F.

- macOS: lsof -i :8080 rồi kill <PID>.

- Bước 3: Chạy lại, mở http://localhost:8080/api/health phải thấy "today":"2026-12-23".

## 3. Cần làm lại dữ liệu mẫu

- Bước 1: Dừng Backend.

- Bước 2: Chạy lại init.sql (lệnh ở Phụ lục 1).

- Bước 3: Chạy lại Backend. Không gõ chung các bước trên một dòng.

## 4. gradlew trên macOS báo Permission denied

- Bước 1: Trong backend/, chạy chmod +x gradlew.

- Bước 2: Chạy lại ./gradlew bootRun.
