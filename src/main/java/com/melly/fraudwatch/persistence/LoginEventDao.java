package com.melly.fraudwatch.persistence;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.melly.fraudwatch.model.LoginEvent;

public class LoginEventDao {

    public void save(LoginEvent event) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(event);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /**
     * Fetch recent login events with optional filters.
     *
     * @param suspiciousOnly if true, only suspicious = true
     * @param ipFilter       partial IP match (LIKE), e.g. "192.168."
     * @param eventType      exact event type ("LOGIN_SUCCESS", "LOGIN_FAILURE", "LOGOUT") or null for all
     * @param maxResults     max rows to return
     */
    public List<LoginEvent> findRecent(boolean suspiciousOnly,
                                       String ipFilter,
                                       String eventType,
                                       int maxResults) {

        List<String> conditions = new ArrayList<>();
        if (suspiciousOnly) {
            conditions.add("e.suspicious = true");
        }
        if (ipFilter != null && !ipFilter.trim().isEmpty()) {
            conditions.add("e.ip like :ipFilter");
        }
        if (eventType != null && !eventType.trim().isEmpty()) {
            conditions.add("e.eventType = :eventType");
        }

        StringBuilder hql = new StringBuilder("from LoginEvent e");
        if (!conditions.isEmpty()) {
            hql.append(" where ");
            hql.append(String.join(" and ", conditions));
        }
        hql.append(" order by e.timestamp desc");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<LoginEvent> query = session.createQuery(hql.toString(), LoginEvent.class);

            if (ipFilter != null && !ipFilter.trim().isEmpty()) {
                query.setParameter("ipFilter", "%" + ipFilter.trim() + "%");
            }
            if (eventType != null && !eventType.trim().isEmpty()) {
                query.setParameter("eventType", eventType.trim());
            }

            query.setMaxResults(maxResults);
            return query.list();
        }
    }
}
