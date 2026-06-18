package com.taskmanager.mapper;

import com.taskmanager.dto.request.CreateHabitRequest;
import com.taskmanager.dto.request.UpdateHabitRequest;
import com.taskmanager.dto.response.HabitResponse;
import com.taskmanager.entity.Habit;

// ──────────────────────────────────────────────────────────────
// Mapper entre entidade Habit e DTOs.
//
// Responsabilidade: converter objetos entre camadas.
// Isso evita que entidades JPA vazem para fora da aplicacao
// (e que DTOs sejam salvos acidentalmente no banco).
// ──────────────────────────────────────────────────────────────
public class HabitMapper {

    private HabitMapper() {}                                                // utilitario — nao instanciavel

    // ─── Cria uma entidade a partir do request de criacao ───
    public static Habit toEntity(CreateHabitRequest request) {
        // Usamos setters (a entidade e mutavel dentro da JPA session)
        Habit habit = new Habit();
        habit.setName(request.name());
        habit.setDescription(request.description());
        habit.setFrequency(request.frequency());
        habit.setActive(true);
        return habit;
    }

    // ─── Atualiza uma entidade existente com dados parciais ───
    // So atualiza campos que vieram preenchidos (nao-null).
    // Isso evita sobrescrever dados com null.
    public static void updateEntity(UpdateHabitRequest request, Habit habit) {
        if (request.name() != null) {
            habit.setName(request.name());
        }
        if (request.description() != null) {
            habit.setDescription(request.description());
        }
        if (request.frequency() != null) {
            habit.setFrequency(request.frequency());
        }
    }

    // ─── Converte entidade para DTO de resposta ───
    public static HabitResponse toResponse(Habit habit) {
        return new HabitResponse(
                habit.getId(),
                habit.getName(),
                habit.getDescription(),
                habit.getFrequency(),
                habit.isActive(),
                habit.getCreatedAt(),
                habit.getUpdatedAt()
        );
    }
}
