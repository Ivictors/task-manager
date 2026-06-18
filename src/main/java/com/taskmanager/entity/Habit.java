package com.taskmanager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// ──────────────────────────────────────────────────────────────
// Entidade JPA que representa um HABITO no banco de dados.
//
// ATENCAO: Esta classe NAO tem metodos de persistencia (save, delete, etc).
// Isso e proposital — seguimos o padrao REPOSITORY (nao Active Record).
// A camada de persistencia fica em HabitRepository.
//
// Princípios SOLID aplicados:
// - Single Responsibility: a entidade só representa o estado do habito
// - DTOs separam a representacao interna da externa (evita vazar entidade)
// ──────────────────────────────────────────────────────────────
@Entity
@Table(name = "habits")
public class Habit {

    // ─── Identificador unico — gerado automaticamente pelo banco ───
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ─── Nome do habito (obrigatorio, max 100 caracteres) ───
    @NotBlank(message = "O nome do habito e obrigatorio")
    @Size(max = 100, message = "O nome deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String name;

    // ─── Descricao opcional do habito ───
    @Size(max = 500, message = "A descricao deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String description;

    // ─── Frequencia: DIARIO | SEMANAL | MENSAL ───
    // Usamos @Enumerated(STRING) para gravar o nome do enum no banco
    // (mais legivel que ordinal numerico).
    @NotNull(message = "A frequencia e obrigatoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Frequency frequency;

    // ─── Se o habido esta ativo (exclusao logica) ───
    // Usamos soft-delete para nao perder historico de logs.
    @Column(nullable = false)
    private boolean active = true;

    // ─── Timestamps gerenciados pelo proprio JPA ───
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ─── Construtor padrao (exigido pelo JPA) ───
    // Deve existir (pode ser protected) para o Hibernate instanciar.
    public Habit() {}

    // ─── Metodos de callback do JPA para preencher timestamps ───
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ─── Metodos para modificar o estado (encapsulamento) ───
    // Seguimos o principio "Tell, Don't Ask": em vez de expor setters,
    // expomos metodos de negocio com nomes semanticos.
    public void updateDetails(String name, String description, Frequency frequency) {
        this.name = name;
        this.description = description;
        this.frequency = frequency;
    }

    public void deactivate() {
        this.active = false;
    }

    public void reactivate() {
        this.active = true;
    }

    // ─── Getters ───
    // Apenas getters — os setters sao substituidos por metodos semanticos.
    // (Excecao: o mapper pode precisar de setters; usaremos construtor + builder.)
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Frequency getFrequency() { return frequency; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ─── Setters para o JPA e mappers (package-private ou public) ───
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setFrequency(Frequency frequency) { this.frequency = frequency; }
    public void setActive(boolean active) { this.active = active; }
}
