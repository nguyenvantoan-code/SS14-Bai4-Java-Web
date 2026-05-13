1. Phân tích bài toán (I/O)
   Input

Khi khách hàng thêm sản phẩm vào giỏ:

customerId
productId
quantity

Ví dụ:

customerId = 1001
productId = 1
quantity = 2
Output mong đợi
TH1 - Reserve thành công

Nếu còn đủ hàng:

Tạo Cart/Order tạm
Giảm stock khả dụng
Đánh dấu trạng thái:
PENDING
Thiết lập thời gian hết hạn:
15 phút
TH2 - Thanh toán thành công

Trong 15 phút:

Chuyển trạng thái:
PAID
Trừ kho vĩnh viễn
TH3 - Hết thời gian

Sau 15 phút chưa thanh toán:

Chuyển trạng thái:
EXPIRED
Hoàn kho
TH4 - Sản phẩm bị xóa

Nếu lúc hoàn kho:

product == null

Hệ thống:

Không crash
Ghi log lỗi
Bỏ qua hoàn kho sản phẩm đã xóa
Vấn đề lớn của Long-running Transaction

Nếu mở transaction suốt 15 phút:

beginTransaction()

→ giữ lock DB rất lâu.

Hậu quả:

Deadlock
Treo database
Giảm performance nghiêm trọng
Không scale được khi nhiều người dùng

=> KHÔNG được giữ transaction dài.

Giải pháp 1
Transaction + Trạng thái đơn tạm (PENDING)
Ý tưởng

Không giữ transaction 15 phút.

Thay vào đó:

Khi reserve

Transaction ngắn:

Kiểm tra stock
Trừ stock
Tạo order:
PENDING
Lưu expireTime

Sau đó commit ngay.

Khi thanh toán thành công

Transaction mới:

PENDING -> PAID
Khi hết hạn

Background job quét:

PENDING && expireTime < now

→ hoàn kho.

Ưu điểm
Không giữ lock lâu
Hiệu năng tốt
Scale cao
Nhược điểm
Cần scheduler/background job
Logic phức tạp hơn transaction thường
Giải pháp 2
Scheduled Task / Hibernate Interceptor
Ý tưởng

Tạo Scheduled Task chạy mỗi phút:

@Scheduled(fixedDelay = 60000)

Task sẽ:

Tìm order hết hạn
Hoàn kho
Chuyển trạng thái EXPIRED
Có thể dùng
Hibernate Interceptor

hoặc:

Quartz Scheduler

hoặc:

Spring Scheduler
Flow
Reserve
tạo order PENDING
giảm stock
Scheduler

quét định kỳ:

expireTime < now
Hoàn kho
tăng stock
update EXPIRED
Ưu điểm
Không giữ transaction lâu
Tự động hóa tốt
Phù hợp ecommerce lớn
Nhược điểm
Có độ trễ vài giây/phút
Cần quản lý background task
Isolation Level đề xuất
READ COMMITTED

Phù hợp nhất:

Hiệu năng ổn
Tránh dirty read
Không nên SERIALIZABLE

Vì:

lock quá mạnh
giảm throughput
dễ nghẽn hệ thống
Phần 2 - So sánh và lựa chọn
Tiêu chí	Transaction PENDING	Scheduler hoàn kho
Tốc độ xử lý	Tốt	Rất tốt
Độ an toàn dữ liệu	Cao	Cao
Tài nguyên DB	Trung bình	Tối ưu
Khả năng scale	Tốt	Rất tốt
Độ phức tạp	Trung bình	Cao hơn
Nguy cơ deadlock	Thấp	Rất thấp
Phù hợp traffic lớn	Khá tốt	Tốt nhất
Chốt lựa chọn
Chọn:
Transaction ngắn + Scheduled Task hoàn kho

Vì:

Ecommerce traffic cao
Không giữ transaction dài
Scale tốt
Giảm deadlock
Được nhiều hệ thống thực tế sử dụng

Ví dụ:

Shopee
Lazada
Amazon

đều dùng kiểu reserve stock + async release.