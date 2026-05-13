public class CartService {

    public String reserveProduct(Long customerId,
                                 Long productId,
                                 int quantity) {

        Session session =
                HibernateUtils.getSessionFactory().openSession();

        Transaction tx = null;

        try {

            tx = session.beginTransaction();

            Product product = session.get(
                    Product.class,
                    productId,
                    LockMode.PESSIMISTIC_WRITE
            );

            if (product == null) {
                return "Sản phẩm không tồn tại";
            }

            if (product.getStock() < quantity) {

                tx.rollback();

                return "Hết hàng";
            }

            // Trừ kho tạm
            product.setStock(
                    product.getStock() - quantity
            );

            session.update(product);

            // Tạo order pending
            Order order = new Order();

            order.setCustomerId(customerId);
            order.setProductId(productId);
            order.setQuantity(quantity);

            order.setStatus("PENDING");

            order.setExpireTime(
                    LocalDateTime.now().plusMinutes(15)
            );

            session.save(order);

            tx.commit();

            return "Giữ hàng thành công trong 15 phút";

        } catch (Exception e) {

            if (tx != null) {
                tx.rollback();
            }

            return "Hệ thống bận, vui lòng thử lại";

        } finally {

            session.close();
        }
    }
}