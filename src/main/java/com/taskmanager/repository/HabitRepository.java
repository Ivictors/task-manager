package com.taskmanager.repository;

import com.taskmanager.entity.Frequency;
import com.taskmanager.entity.Habit;

import java.util.List;
import java.util.Optional;

// ──────────────────────────────────────────────────────────────
// Interface do repositorio de Habitos.
//
// Vantagem da interface: podemos trocar a implementacao sem
// afetar as camadas superiores (DIP — Dependency Inversion Principle).
//
// A implementacao concreta (HabitRepositoryImpl) usa PanacheRepository
// para metodos prontos como persist(), findById(), delete().
// ──────────────────────────────────────────────────────────────
public interface HabitRepository {

    Habit save(Habit habit);

    Habit findById(Long id);

    Optional<Habit> findByIdOptional(Long id);

    List<Habit> findAllActive();

    List<Habit> findByFrequency(Frequency frequency);

    List<Habit> findByActiveAndFrequency(boolean active, Frequency frequency);

    void delete(Habit habit);

    boolean existsById(Long id);
}
