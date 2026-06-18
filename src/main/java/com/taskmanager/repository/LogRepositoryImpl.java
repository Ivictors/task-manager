package com.taskmanager.repository;

import com.taskmanager.entity.HabitLog;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class LogRepositoryImpl implements LogRepository {

    private final EntityManager em;

    public LogRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public HabitLog save(HabitLog log) {
        if (log.getId() == null) {
            em.persist(log);
            return log;
        } else {
            return em.merge(log);
        }
    }

    @Override
    public Optional<HabitLog> findById(Long id) {
        return Optional.ofNullable(em.find(HabitLog.class, id));
    }

    @Override
    public List<HabitLog> findByHabitId(Long habitId) {
        return em.createQuery(
                "SELECT l FROM HabitLog l WHERE l.habit.id = :hid ORDER BY l.completedDate DESC",
                HabitLog.class
        )
                .setParameter("hid", habitId)
                .getResultList();
    }

    @Override
    public List<HabitLog> findByHabitIdAndDateRange(Long habitId, LocalDate start, LocalDate end) {
        return em.createQuery(
                "SELECT l FROM HabitLog l WHERE l.habit.id = :hid AND l.completedDate BETWEEN :start AND :end ORDER BY l.completedDate DESC",
                HabitLog.class
        )
                .setParameter("hid", habitId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    @Override
    public Optional<HabitLog> findByHabitIdAndCompletedDate(Long habitId, LocalDate completedDate) {
        try {
            HabitLog result = em.createQuery(
                    "SELECT l FROM HabitLog l WHERE l.habit.id = :hid AND l.completedDate = :date",
                    HabitLog.class
            )
                    .setParameter("hid", habitId)
                    .setParameter("date", completedDate)
                    .getSingleResult();
            return Optional.of(result);
        } catch (jakarta.persistence.NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public void delete(HabitLog log) {
        // Precisamos mesclar (merge) se o log estiver detached
        em.remove(em.contains(log) ? log : em.merge(log));
    }

    @Override
    public boolean existsById(Long id) {
        return em.find(HabitLog.class, id) != null;
    }
}
