package com.taskmanager.repository;

import com.taskmanager.entity.Frequency;
import com.taskmanager.entity.Habit;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;
import java.util.Optional;

// ──────────────────────────────────────────────────────────────
// Implementacao concreta do repositorio de Habitos.
//
// Em vez de estender PanacheRepository (que causa conflito de
// metodos com a interface customizada), injetamos EntityManager
// diretamente. Isso e mais explicito e didatico.
//
// O Hibernate faz consultas JPQL (Java Persistence Query Language).
// ──────────────────────────────────────────────────────────────
@ApplicationScoped
public class HabitRepositoryImpl implements HabitRepository {

    private final EntityManager em;

    public HabitRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Habit save(Habit habit) {
        if (habit.getId() == null) {
            // INSERT: persiste e ja retorna com ID preenchido
            em.persist(habit);
            return habit;
        } else {
            // UPDATE: faz merge (atualiza entidade existente)
            return em.merge(habit);
        }
    }

    @Override
    public Habit findById(Long id) {
        return em.find(Habit.class, id);
    }

    @Override
    public Optional<Habit> findByIdOptional(Long id) {
        return Optional.ofNullable(em.find(Habit.class, id));
    }

    @Override
    public List<Habit> findAllActive() {
        return em.createQuery(
                "SELECT h FROM Habit h WHERE h.active = true ORDER BY h.createdAt DESC",
                Habit.class
        ).getResultList();
    }

    @Override
    public List<Habit> findByFrequency(Frequency frequency) {
        return em.createQuery(
                "SELECT h FROM Habit h WHERE h.frequency = :freq AND h.active = true ORDER BY h.createdAt DESC",
                Habit.class
        )
                .setParameter("freq", frequency)
                .getResultList();
    }

    @Override
    public List<Habit> findByActiveAndFrequency(boolean active, Frequency frequency) {
        return em.createQuery(
                "SELECT h FROM Habit h WHERE h.active = :act AND h.frequency = :freq ORDER BY h.createdAt DESC",
                Habit.class
        )
                .setParameter("act", active)
                .setParameter("freq", frequency)
                .getResultList();
    }

    @Override
    public void delete(Habit habit) {
        // Soft-delete: apenas marca como inativo
        habit.deactivate();
        em.merge(habit);
    }

    @Override
    public boolean existsById(Long id) {
        return em.find(Habit.class, id) != null;
    }
}
