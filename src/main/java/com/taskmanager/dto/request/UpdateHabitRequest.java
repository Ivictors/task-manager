package com.taskmanager.dto.request;

import com.taskmanager.entity.Frequency;
import jakarta.validation.constraints.Size;

// ──────────────────────────────────────────────────────────────
// DTO de entrada para ATUALIZAR um habito existente.
//
// Diferente do CreateHabitRequest, aqui todos os campos sao
// opcionais (o usuario pode enviar so os que quer alterar).
// Por isso NAO usamos @NotBlank/@NotNull — apenas @Size para
// validar quando o campo ESTA presente.
// ──────────────────────────────────────────────────────────────
public record UpdateHabitRequest(

    @Size(max = 100, message = "Nome deve ter no maximo 100 caracteres")
    String name,

    @Size(max = 500, message = "Descricao deve ter no maximo 500 caracteres")
    String description,

    Frequency frequency

) {}
