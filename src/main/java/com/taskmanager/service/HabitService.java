package com.taskmanager.service;

import com.taskmanager.dto.request.CreateHabitRequest;
import com.taskmanager.dto.request.UpdateHabitRequest;
import com.taskmanager.dto.response.HabitResponse;
import com.taskmanager.entity.Frequency;
import com.taskmanager.entity.Habit;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.mapper.HabitMapper;
import com.taskmanager.repository.HabitRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class HabitService {

    private final HabitRepository habitRepository;

    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    public List<HabitResponse> listAll(Frequency frequency) {
        List<Habit> habits = (frequency != null)
                ? habitRepository.findByFrequency(frequency)
                : habitRepository.findAllActive();

        return habits.stream()
                .map(HabitMapper::toResponse)
                .toList();
    }

    public HabitResponse findById(Long id) {
        Habit habit = habitRepository.findById(id);
        if (habit == null) {
            throw new ResourceNotFoundException("Habit", id);
        }
        return HabitMapper.toResponse(habit);
    }

    public HabitResponse create(CreateHabitRequest request) {
        Habit habit = HabitMapper.toEntity(request);
        habit = habitRepository.save(habit);
        return HabitMapper.toResponse(habit);
    }

    public HabitResponse update(Long id, UpdateHabitRequest request) {
        Habit habit = habitRepository.findById(id);
        if (habit == null) {
            throw new ResourceNotFoundException("Habit", id);
        }

        HabitMapper.updateEntity(request, habit);
        habit = habitRepository.save(habit);
        return HabitMapper.toResponse(habit);
    }

    public void delete(Long id) {
        Habit habit = habitRepository.findById(id);
        if (habit == null) {
            throw new ResourceNotFoundException("Habit", id);
        }
        habitRepository.delete(habit);
    }
}
