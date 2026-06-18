package com.taskmanager.repository;

import com.taskmanager.entity.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

@ApplicationScoped
public class UserRepositoryImpl implements UserRepository {

    private final EntityManager em;

    public UserRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try {
            User result = em.createQuery(
                    "SELECT u FROM User u WHERE u.username = :uname",
                    User.class
            )
                    .setParameter("uname", username)
                    .getSingleResult();
            return Optional.of(result);
        } catch (jakarta.persistence.NoResultException e) {
            return Optional.empty();
        }
    }
}
