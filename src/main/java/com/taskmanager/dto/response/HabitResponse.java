package com.taskmanager.dto.response;

import com.fasterxml.jackson.annotation.JsonView;
import com.taskmanager.dto.Views;
import com.taskmanager.entity.Frequency;

import java.time.LocalDateTime;

// ──────────────────────────────────────────────────────────────
// DTO de SAIDA para representar um Habito.
//
// Usamos @JsonView para controlar a serializacao:
//   - Views.Public:     id, name, frequency (listagem)
//   - Views.Detailed:   tudo + description, active, timestamps (detalhe)
//
// Conceito do guia (secao "JsonView support"): permite diferentes
// representacoes do mesmo objeto sem criar DTOs separados.
// ──────────────────────────────────────────────────────────────
public record HabitResponse(

    @JsonView(Views.Public.class)
    Long id,

    @JsonView(Views.Public.class)
    String name,

    @JsonView(Views.Detailed.class)
    String description,

    @JsonView(Views.Public.class)
    Frequency frequency,

    @JsonView(Views.Detailed.class)
    boolean active,

    @JsonView(Views.Detailed.class)
    LocalDateTime createdAt,

    @JsonView(Views.Detailed.class)
    LocalDateTime updatedAt

) {}
