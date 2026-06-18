package com.taskmanager.dto.request;

import com.taskmanager.entity.Frequency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// ──────────────────────────────────────────────────────────────
// DTO de entrada para CRIAR um novo habito.
//
// Usamos um Java RECORD (imutavel, conciso) em vez de classe com
// getters/setters. Perfeito para DTOs.
//
// As anotacoes de validacao (javax.validation / jakarta.validation)
// sao automaticamente processadas pelo Quarkus REST:
// se a validacao falhar, retorna 400 automaticamente.
// ──────────────────────────────────────────────────────────────
public record CreateHabitRequest(

    @NotBlank(message = "Nome do habito e obrigatorio")
    @Size(max = 100, message = "Nome deve ter no maximo 100 caracteres")
    String name,

    @Size(max = 500, message = "Descricao deve ter no maximo 500 caracteres")
    String description,

    @NotNull(message = "Frequencia e obrigatoria")
    Frequency frequency

) {}
