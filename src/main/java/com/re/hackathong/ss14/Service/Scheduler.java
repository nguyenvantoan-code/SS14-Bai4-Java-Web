@Scheduled(fixedDelay = 60000)
public void releaseExpiredOrders() {

    Session session =
            HibernateUtils.getSessionFactory().openSession();

    Transaction tx = null;

    try {

        tx = session.beginTransaction();

        List<Order> expiredOrders =
                session.createQuery(
                                "FROM Order WHERE status = :status " +
                                        "AND expireTime < :now",
                                Order.class
                        )
                        .setParameter("status", "PENDING")
                        .setParameter("now", LocalDateTime.now())
                        .list();

        for (Order order : expiredOrders) {

            Product product =
                    session.get(Product.class,
                            order.getProductId());

            // Nếu product bị xóa
            if (product != null) {

                product.setStock(
                        product.getStock()
                                + order.getQuantity()
                );

                session.update(product);
            }

            order.setStatus("EXPIRED");

            session.update(order);
        }

        tx.commit();

    } catch (Exception e) {

        if (tx != null) {
            tx.rollback();
        }

        System.out.println(e.getMessage());

    } finally {

        session.close();
    }
}