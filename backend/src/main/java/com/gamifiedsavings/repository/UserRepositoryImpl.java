package com.gamifiedsavings.repository;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.model.UserAchievement;

public class UserRepositoryImpl implements UserRepositorySwing {
    
    private final SessionFactory sessionFactory;
    
    public UserRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        Session session = sessionFactory.openSession();
        try {
            // First, get the user without the collections
            String userHql = "FROM User u WHERE u.username = :username";
            User user = session.createQuery(userHql, User.class)
                .setParameter("username", username)
                .uniqueResult();

            if (user == null) {
                return Optional.empty();
            }

            // Then initialize the collections in separate queries to avoid Cartesian product
            initializeUserCollections(session, user);
            
            return Optional.of(user);
        } catch (Exception e) {
            throw new RuntimeException("Error finding user by username", e);
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    
    private void initializeUserCollections(Session session, User user) {
        // Initialize achievements
        String achievementsHql = "SELECT ua FROM UserAchievement ua WHERE ua.user.id = :userId";
        List<UserAchievement> achievements = session.createQuery(achievementsHql, UserAchievement.class)
            .setParameter("userId", user.getId())
            .getResultList();
        user.setAchievements(achievements);
        
        // Initialize savings goals
        String goalsHql = "SELECT sg FROM SavingsGoal sg WHERE sg.user.id = :userId";
        List<SavingsGoal> goals = session.createQuery(goalsHql, SavingsGoal.class)
            .setParameter("userId", user.getId())
            .getResultList();
        user.setSavingsGoals(goals);
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        try (Session session = sessionFactory.openSession()) {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", email);
            return query.uniqueResultOptional();
        } catch (Exception e) {
            throw new RuntimeException("Error finding user by email", e);
        }
    }
    
    @Override
    public boolean existsByUsername(String username) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM User WHERE username = :username", Long.class);
            query.setParameter("username", username);
            return query.uniqueResult() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Error checking if username exists", e);
        }
    }
    
    @Override
    public boolean existsByEmail(String email) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM User WHERE email = :email", Long.class);
            query.setParameter("email", email);
            return query.uniqueResult() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Error checking if email exists", e);
        }
    }
    
    @Override
    public List<User> findTopUsersByPoints() {
        try (Session session = sessionFactory.openSession()) {
            Query<User> query = session.createQuery("FROM User ORDER BY totalPoints DESC", User.class);
            query.setMaxResults(10);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding top users by points", e);
        }
    }
    
    @Override
    public List<User> findTopUsersByStreak() {
        try (Session session = sessionFactory.openSession()) {
            Query<User> query = session.createQuery("FROM User ORDER BY longestStreak DESC", User.class);
            query.setMaxResults(10);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding top users by streak", e);
        }
    }
    
    @Override
    public User save(User user) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            if (user.getId() == null) {
                session.persist(user);
            } else {
                user = session.merge(user);
            }
            transaction.commit();
            return user;
        } catch (Exception e) {
            if (transaction != null) {
                try {
                    transaction.rollback();
                } catch (Exception ex) {
                    // Log rollback exception if needed
                    System.err.println("Error during transaction rollback: " + ex.getMessage());
                }
            }
            throw new RuntimeException("Error saving user: " + e.getMessage(), e);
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
    public Optional<User> findById(Long id) {
        Session session = sessionFactory.openSession();
        try {
            // First, get the user without the collections
            String userHql = "FROM User u WHERE u.id = :id";
            User user = session.createQuery(userHql, User.class)
                .setParameter("id", id)
                .uniqueResult();

            if (user == null) {
                return Optional.empty();
            }

            // Then initialize the collections in separate queries
            initializeUserCollections(session, user);
            
            return Optional.of(user);
        } catch (Exception e) {
            throw new RuntimeException("Error finding user by ID", e);
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
}
