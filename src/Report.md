Phần 1 - Phân tích
Luồng chạy hiện tại
Order order = session.get(Order.class, orderId);

Nếu tìm thấy đơn hàng → tiếp tục

Bước 1: Hủy đơn
order.setStatus("CANCELLED");
session.update(order);

Lúc này trạng thái đơn đã được đưa vào session và có thể flush xuống DB.

Bước 2: Hoàn kho
Product product = session.get(Product.class, order.getProductId());

Giả sử:

order.getProductId() == null

hoặc product không tồn tại

→ xảy ra lỗi:
NullPointerException

hoặc

IllegalArgumentException

→ chương trình nhảy vào catch

Nhưng vì không có Transaction nên:

Code đang chạy kiểu từng lệnh độc lập (auto-commit ngầm)

Nghĩa là
Lệnh update Order có thể đã ghi xuống DB
Lệnh update Product chưa chạy hoặc bị lỗi

Kết quả:

Order	Product Stock
CANCELLED	Không được hoàn lại
Thiệt hại gây ra

Hệ thống hiểu rằng đơn đã hủy thành công nên:

Khách hàng có thể được hoàn tiền
Kho lại không tăng số lượng

=> Sai lệch tồn kho thực tế

Ví dụ:

Kho còn:

10 sản phẩm

Khách đặt:

2 sản phẩm

Kho giảm còn:
8

Nếu hủy đơn mà rollback không xảy ra:

Đơn chuyển CANCELLED
Kho vẫn là 8

Trong khi đúng phải là:

10

=> thất thoát tồn kho logic, gây sai báo cáo bán hàng.

Thiếu các lệnh Transaction

Cần có:

1. Khởi tạo transaction
   Transaction tx = session.beginTransaction();
2. Commit khi thành công
3. tx.commit();
3. Rollback khi lỗi
   tx.rollback();