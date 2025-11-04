package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class SavingsGoalRepositorySwingImpl implements SavingsGoalRepositorySwing {
    
    private final SessionFactory sessionFactory;
    
    public SavingsGoalRepositorySwingImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    
    @Override
    public List<SavingsGoal> findByUserOrderByCreatedAtDesc(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<SavingsGoal> query = session.createQuery(
                "FROM SavingsGoal WHERE user = :user ORDER BY createdAt DESC", 
                SavingsGoal.class);
            query.setParameter("user", user);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding goals by user", e);
        }
    }
    
    @Override
    public List<SavingsGoal> findActiveGoalsByUser(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<SavingsGoal> query = session.createQuery(
                "FROM SavingsGoal WHERE user = :user AND status = :status", 
                SavingsGoal.class);
            query.setParameter("user", user);
            query.setParameter("status", SavingsGoal.GoalStatus.ACTIVE);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding active goals", e);
        }
    }
    
    @Override
    public List<SavingsGoal> findCompletedGoalsByUser(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<SavingsGoal> query = session.createQuery(
                "FROM SavingsGoal WHERE user = :user AND currentAmount >= targetAmount", 
                SavingsGoal.class);
            query.setParameter("user", user);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding completed goals", e);
        }
    }
    
    @Override
    public Long countCompletedGoalsByUser(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM SavingsGoal WHERE user = :user AND status = :status", 
                Long.class);
            query.setParameter("user", user);
            query.setParameter("status", SavingsGoal.GoalStatus.COMPLETED);
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting completed goals", e);
        }
    }
    
    @Override
    public BigDecimal getTotalSavedByUser(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<BigDecimal> query = session.createQuery(
                "SELECT SUM(currentAmount) FROM SavingsGoal WHERE user = :user", 
                BigDecimal.class);
            query.setParameter("user", user);
            BigDecimal result = query.uniqueResult();
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
            throw new RuntimeException("Error calculating total saved", e);
        }
    }
    
    @Override
    public SavingsGoal save(SavingsGoal goal) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            if (goal.getId() == null) {
                session.persist(goal);
            } else {
                goal = session.merge(goal);
            }
            transaction.commit();
            return goal;
        } catch (Exception e) {
            if (transaction != null) {
                try {
                    transaction.rollback();
                } catch (Exception ex) {
                    System.err.println("Error during transaction rollback: " + ex.getMessage());
                }
            }
            throw new RuntimeException("Error saving goal: " + e.getMessage(), e);
        } finally {
            if (session != null) {
                try {
                    session.close();
                } catch (Exception e) {
                    System.err.println("Error closing session: " + e.getMessage());
                }
            }
        }
    }
    
    @Override
    public Optional<SavingsGoal> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            SavingsGoal goal = session.get(SavingsGoal.class, id);
            return Optional.ofNullable(goal);
        } catch (Exception e) {
            throw new RuntimeException("Error finding goal by ID", e);
        }
    }
    
    @Override
    public void deleteById(Long id) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            SavingsGoal goal = session.get(SavingsGoal.class, id);
            if (goal != null) {
                session.remove(goal);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                try {
                    transaction.rollback();
                } catch (Exception ex) {
                    System.err.println("Error during transaction rollback: " + ex.getMessage());
                }
            }
            throw new RuntimeException("Error deleting goal: " + e.getMessage(), e);
        } finally {
            if (session != null) {
                try {
                    session.close();
                } catch (Exception e) {
                    System.err.println("Error closing session: " + e.getMessage());
                }
            }
        }
    }
}