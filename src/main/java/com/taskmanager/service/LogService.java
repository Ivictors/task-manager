package com.taskmanager.service;

import com.taskmanager.dto.request.CreateLogRequest;
import com.taskmanager.dto.response.LogResponse;
import com.taskmanager.entity.Habit;
import com.taskmanager.entity.HabitLog;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.mapper.LogMapper;
import com.taskmanager.repository.HabitRepository;
import com.taskmanager.repository.LogRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
@Transactional
public class LogService {

    private final LogRepository logRepository;
    private final HabitRepository habitRepository;

    public LogService(LogRepository logRepository, HabitRepository habitRepository) {
        this.logRepository = logRepository;
        this.habitRepository = habitRepository;
    }

    public List<LogResponse> listByHabit(Long habitId, LocalDate startDate, LocalDate endDate) {
        if (!habitRepository.existsById(habitId)) {
            throw new ResourceNotFoundException("Habit", habitId);
        }

        List<HabitLog> logs;
        if (startDate != null && endDate != null) {
            logs = logRepository.findByHabitIdAndDateRange(habitId, startDate, endDate);
        } else {
            logs = logRepository.findByHabitId(habitId);
        }

        return logs.stream()
                .map(LogMapper::toResponse)
                .toList();
    }

    public LogResponse create(Long habitId, CreateLogRequest request) {
        Habit habit = habitRepository.findById(habitId);
        if (habit == null) {
            throw new ResourceNotFoundException("Habit", habitId);
        }

        LocalDate completedDate = request.completedDate() != null
                ? request.completedDate()
                : LocalDate.now();

        HabitLog log = new HabitLog(habit, completedDate, request.note());
        log = logRepository.save(log);
        return LogMapper.toResponse(log);
    }

    public LogResponse toggleToday(Long habitId) {
        Habit habit = habitRepository.findById(habitId);
        if (habit == null) {
            throw new ResourceNotFoundException("Habit", habitId);
        }

        LocalDate today = LocalDate.now();

        var existingLog = logRepository.findByHabitIdAndCompletedDate(habitId, today);

        if (existingLog.isPresent()) {
            logRepository.delete(existingLog.get());
            return null;
        } else {
            HabitLog newLog = new HabitLog(habit, today, null);
            newLog = logRepository.save(newLog);
            return LogMapper.toResponse(newLog);
        }
    }

    public void deleteLog(Long logId) {
        HabitLog log = logRepository.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("HabitLog", logId));

        logRepository.delete(log);
    }
}
