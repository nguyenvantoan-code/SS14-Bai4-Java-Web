public void cancelOrder(Long orderId) {

    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction transaction = null;

    try {

        // Bắt đầu transaction
        transaction = session.beginTransaction();

        // Tìm đơn hàng
        Order order = session.get(Order.class, orderId);

        if (order == null) {
            throw new Exception("Đơn hàng không tồn tại!");
        }

        // Bước 1: Hủy đơn
        order.setStatus("CANCELLED");
        session.update(order);

        // Kiểm tra productId
        if (order.getProductId() == null) {
            throw new Exception("Không tìm thấy sản phẩm của đơn hàng!");
        }

        // Bước 2: Hoàn kho
        Product product =
                session.get(Product.class, order.getProductId());

        if (product == null) {
            throw new Exception("Sản phẩm không tồn tại!");
        }

        product.setStock(
                product.getStock() + order.getQuantity()
        );

        session.update(product);

        // Commit
        transaction.commit();

        System.out.println("Hủy đơn thành công!");

    } catch (Exception e) {

        // Rollback nếu lỗi
        if (transaction != null) {
            transaction.rollback();
        }

        System.out.println("Lỗi: " + e.getMessage());

    } finally {
        session.close();
    }
}