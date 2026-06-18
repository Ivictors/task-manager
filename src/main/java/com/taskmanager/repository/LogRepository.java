package com.taskmanager.repository;

import com.taskmanager.entity.HabitLog;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LogRepository {

    HabitLog save(HabitLog log);

    Optional<HabitLog> findById(Long id);

    List<HabitLog> findByHabitId(Long habitId);

    List<HabitLog> findByHabitIdAndDateRange(Long habitId, LocalDate start, LocalDate end);

    Optional<HabitLog> findByHabitIdAndCompletedDate(Long habitId, LocalDate completedDate);

    void delete(HabitLog log);

    boolean existsById(Long id);
}
