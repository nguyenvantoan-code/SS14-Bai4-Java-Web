package com.re.hackathong.ss14.Service;

import com.re.hackathong.ss14.entity.Order;
import com.re.hackathong.ss14.entity.Product;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.data.jpa.provider.HibernateUtils;

public class FlashSaleService {

    public String buyNow(Long productId,
                         Long customerId,
                         int quantity) {

        Session session =
                HibernateUtils.getSessionFactory().openSession();

        Transaction tx = null;

        try {

            // Begin Transaction
            tx = session.beginTransaction();

            // Khóa dòng dữ liệu sản phẩm
            Product product = session.get(
                    Product.class,
                    productId,
                    LockMode.PESSIMISTIC_WRITE
            );

            if (product == null) {
                return "Sản phẩm không tồn tại";
            }

            // Kiểm tra tồn kho
            if (product.getStock() < quantity) {

                tx.rollback();

                return "Hết hàng";
            }

            // Trừ kho
            product.setStock(
                    product.getStock() - quantity
            );

            session.update(product);

            // Tạo order
            Order order = new Order();

            order.setCustomerId(customerId);
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("SUCCESS");

            session.save(order);

            // Commit
            tx.commit();

            return "Mua hàng thành công";

        } catch (Exception e) {

            // Rollback nếu lỗi
            if (tx != null) {
                tx.rollback();
            }

            System.out.println(e.getMessage());

            return "Hệ thống đang bận, vui lòng thử lại sau";

        } finally {

            session.close();
        }
    }
}