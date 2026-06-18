package com.taskmanager.dto.request;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// ──────────────────────────────────────────────────────────────
// DTO de entrada para registrar a CONCLUSAO de um habito.
//
// completedDate opcional: se nao enviar, assume a data atual
// (logica fica no service, nao no DTO).
// ──────────────────────────────────────────────────────────────
public record CreateLogRequest(

    // ─── Data da conclusao (opcional, default = hoje) ───
    LocalDate completedDate,

    // ─── Anotacao opcional sobre esta conclusao ───
    @Size(max = 500, message = "Anotacao deve ter no maximo 500 caracteres")
    String note

) {}
