# Đặc tả ClinicQ – Đề 07

ClinicQ hỗ trợ lễ tân đặt lịch, check-in, đổi lịch, chốt tiền và báo cáo theo bác sĩ. Phạm vi ngoài bài gồm quản lý hồ sơ y khoa, đăng nhập, thanh toán trực tuyến, gửi thông báo và thêm chức năng huỷ mới. Danh sách vẫn hiển thị lịch đã huỷ từ dữ liệu hiện có.

## Quy tắc chung

- TODAY lấy từ `CLINICQ_TODAY`, mặc định `2026-12-23`. Ngày đúng dạng ngày lịch `YYYY-MM-DD`, giờ đúng dạng `HH:mm`.
- Giờ bắt đầu phải là phút 00 hoặc 30 trong các khoảng 08:00–11:30 và 13:30–16:30. Một bác sĩ chỉ có một lịch giữ cùng khung ngày và giờ. BOOKED, CHECKED_IN và COMPLETED giữ khung. CANCELLED giải phóng khung.
- Phí khám được chốt theo bác sĩ tại lúc đặt. Tổng phí và số tiền giảm là số nguyên VND. Làm tròn nửa lên đến nghìn đồng, ví dụ 34.500 thành 35.000.
- API trả lỗi có trường `error`, 400 cho dữ liệu sai, 404 cho ID không tồn tại và 409 cho vi phạm trạng thái hoặc quy tắc.

## 4.1. Danh sách và check-in

- Danh sách theo ID tăng dần. Tìm một phần tên bệnh nhân, bỏ khoảng trắng hai đầu, không phân biệt hoa thường. Tên rỗng hoặc toàn khoảng trắng tương đương không lọc.
- Ba bộ lọc tên, trạng thái, chuyên khoa áp dụng đồng thời. Chuyên khoa hợp lệ là GENERAL, PEDIATRICS, DERMATOLOGY. Giá trị sai trả 400.
- Chỉ lịch BOOKED và hẹn đúng TODAY được check-in. Nhận `arrivalTime` hợp lệ, lưu giờ đến, chuyển CHECKED_IN. Đến sớm hoặc trễ đúng 15 phút vẫn được.

### Quyết định về trường hợp đến trễ quá 15 phút

**Câu hỏi.** Khi bệnh nhân đến sau mốc 15 phút, lễ tân có được check-in và có phát sinh phí ngay không?

**Quyết định.** Chặn check-in với HTTP 409, lịch giữ BOOKED, giờ đến không được ghi và không phát sinh phí. Lễ tân kiểm tra khung trống và dùng chức năng đổi lịch nếu bệnh nhân đồng ý. Nếu đổi lịch, áp dụng phí đổi lịch theo quy tắc thông thường.

**Lý do.** Giữ khung khám kế tiếp và để lễ tân thống nhất với bệnh nhân trước khi thay đổi lịch hoặc tính phí.

**Ca nghiệm thu.** Lịch #12 hẹn 10:30 ngày 23/12, gửi `arrivalTime=10:50` phải trả 409. Đọc lại lịch phải thấy BOOKED, `arrivalTime=null` và phí đổi vẫn bằng 0.

## 4.2. Đổi lịch và lịch sử

- Chỉ đổi BOOKED còn hạn, bao gồm lịch hẹn đúng TODAY. Lịch quá ngày hoặc đã đổi đủ hai lần trả 409.
- Ngày mới từ TODAY + 1 tới TODAY + 14, gồm cả hai đầu. Giờ mới phải là khung khám hợp lệ. Cặp ngày giờ mới trùng cặp hiện tại trả 400. Trùng lịch khác đang giữ khung của cùng bác sĩ trả 409.
- Số ngày báo trước tính từ TODAY tới ngày hẹn cũ. Từ ba ngày miễn phí, một hoặc hai ngày tính 15%, cùng ngày tính 30% trên phí khám, làm tròn đến nghìn. Đổi ngày giờ, tăng bộ đếm và cộng phí, giữ bác sĩ và giá khám.
- Lưu từng lần vào MySQL gồm ngày giờ cũ, ngày giờ mới, phí và ngày thực hiện. Trả lịch đã cập nhật, phí lần đổi và lịch sử. Các lịch mẫu đã có bộ đếm và tổng phí được giữ đúng dữ liệu gốc, chi tiết được hiển thị theo các dòng lịch sử thực tế.

## 4.3. Hoàn tất và báo cáo

- Chỉ lịch CHECKED_IN được hoàn tất. Phí dịch vụ bỏ trống mặc định 0, nếu truyền phải là số nguyên không âm. Mã ưu đãi được bỏ trống hoặc phải đúng `HEALTH10` từng ký tự, kể cả hoa thường và khoảng trắng.
- Giảm 10% trên phí khám cộng phí dịch vụ, làm tròn đến nghìn rồi áp trần 50.000 VND. Tổng thu bằng phí khám cộng phí đổi và phí dịch vụ trừ giảm giá. Lưu các khoản tiền, mã, trạng thái COMPLETED và ngày hoàn tất TODAY. Check-in và đổi lịch sau đó trả 409.
- Báo cáo theo **ngày hẹn**, từ `from` tới `to` gồm hai đầu. Thiếu, sai ngày hoặc khoảng đảo trả 400. Trả mọi bác sĩ theo ID tăng dần với số COMPLETED, số CANCELLED và tổng thu của COMPLETED. BOOKED và CHECKED_IN không cộng vào thống kê.

## Bàn giao

React thực hiện được các luồng nghiệp vụ, giữ chức năng đặt lịch sẵn có và đọc lại dữ liệu MySQL sau khi tải lại. Phần phản biện ba lỗi kỹ thuật và bằng chứng chạy thật nằm trong [submission.md](submission.md).
