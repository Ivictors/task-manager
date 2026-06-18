package com.taskmanager.dto.response;

import java.time.Instant;

// ──────────────────────────────────────────────────────────────
// DTO padrao para respostas de erro.
// Usado pelo GlobalExceptionMapper para devolver JSON consistente.
// ──────────────────────────────────────────────────────────────
public record ErrorResponse(

    int status,             // codigo HTTP (ex: 404, 400, 500)
    String message,         // mensagem para o cliente
    Instant timestamp       // quando o erro ocorreu

) {}
