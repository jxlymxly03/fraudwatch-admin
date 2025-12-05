package com.melly.fraudwatch.persistence;

import com.melly.fraudwatch.model.User;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class Bootstrap {

    public static void seed() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = (Long) session.createQuery("select count(u.id) from User u").uniqueResult();

            if (count == null || count == 0L) {
                Transaction tx = session.beginTransaction();
                User admin = new User(
                        "admin",
                        "admin123",
                        "System Administrator",
                        "admin@fraudwatch.local"
                );
                session.save(admin);
                tx.commit();
                System.out.println("🌱 Seeded default admin user: admin / admin123");
            }
        } catch (Exception e) {
            System.err.println("Bootstrap seed failed: " + e.getMessage());
        }
    }
}
