1. Phân tích bài toán (I/O)
   Input

Khi khách hàng nhấn "Mua ngay":

productId
customerId
quantity

Ví dụ:

productId = 1
customerId = 101
quantity = 1
Output mong đợi
TH1: Còn hàng

Hệ thống:

Tạo Order thành công
Trừ kho thành công
Commit transaction

Kết quả:

"Mua hàng thành công"
TH2: Hết hàng

Nếu stock < quantity

Kết quả:

"Hết hàng"
TH3: Có tranh chấp đồng thời (Concurrency)

Ví dụ:

2 thread cùng mua sản phẩm cuối cùng

Kết quả:

"Hệ thống đang bận, vui lòng thử lại sau"
2. Phân tích lỗi Over-selling
   Tình huống nguy hiểm

Kho chỉ còn:

stock = 1

Nhưng có:

Thread A
Thread B

cùng chạy.

Nếu KHÔNG có locking
Thread A đọc:
stock = 1
Thread B cũng đọc:
stock = 1

Cả hai đều thấy còn hàng.

Sau đó:

stock = stock - 1

→ cả 2 cùng tạo order thành công.

Kết quả:

Kho thực tế	Đơn tạo
1 máy	2 đơn

=> BÁN LỐ (Over-selling)

3. Đề xuất giải pháp

Có 2 hướng phổ biến:

Giải pháp	Ý tưởng
Optimistic Lock	Dùng @Version
Pessimistic Lock	Khóa dòng dữ liệu khi transaction chạy
4. Chọn giải pháp
   Đề xuất: Pessimistic Write Lock

Vì Flash Sale có:

Rất nhiều người truy cập cùng lúc
Tỷ lệ tranh chấp cực cao

→ dùng:

LockMode.PESSIMISTIC_WRITE

để khóa record sản phẩm.

5. Ý tưởng hoạt động

Khi Thread A đang mua:

Product bị khóa
Thread B phải chờ

Sau khi A commit:

Nếu còn hàng → B mua tiếp
Nếu hết hàng → báo hết hàng

=> Không thể bán lố.

6. Flow xử lý Transaction
   Bước 1

Mở Session

Bước 2

Begin Transaction

tx = session.beginTransaction();
Bước 3

Lấy Product bằng Pessimistic Lock

LockMode.PESSIMISTIC_WRITE
Bước 4

Kiểm tra stock

Nếu hết hàng
rollback

và trả:

"Hết hàng"
Bước 5

Nếu còn hàng:

Trừ stock
Tạo Order
Bước 6

Commit transaction

Bước 7

Nếu có lỗi:

rollback
bắt exception
trả thông báo thân thiện