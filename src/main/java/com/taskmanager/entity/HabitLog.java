package com.taskmanager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

// ──────────────────────────────────────────────────────────────
// Entidade JPA que representa um registro de CONCLUSAO de um habito.
// Cada vez que o usuario marca um habito como "feito", criamos um HabitLog.
//
// Relacionamento: MUITOS logs pertencem a UM habito (ManyToOne).
// ──────────────────────────────────────────────────────────────
@Entity
@Table(name = "habit_logs")
public class HabitLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ─── Habito associado (muitos logs para um habito) ───
    // FetchType.LAZY: so carrega o habito do banco quando acessado.
    // Isso evita trazer dados desnecessarios em consultas de listagem.
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;

    // ─── Data em que o habito foi concluido ───
    // Usamos LocalDate (sem hora) porque a conclusao e por dia.
    @NotNull
    @Column(name = "completed_date", nullable = false)
    private LocalDate completedDate;

    // ─── Anotacao opcional sobre esta conclusao ───
    @Size(max = 500, message = "A anotacao deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String note;

    // ─── Timestamp de criacao (quando o log foi registrado) ───
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected HabitLog() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.completedDate == null) {
            this.completedDate = LocalDate.now();
        }
    }

    // ─── Construtor semantico (em vez de setters publicos) ───
    public HabitLog(Habit habit, LocalDate completedDate, String note) {
        this.habit = habit;
        this.completedDate = completedDate != null ? completedDate : LocalDate.now();
        this.note = note;
    }

    // ─── Getters ───
    public Long getId() { return id; }
    public Habit getHabit() { return habit; }
    public LocalDate getCompletedDate() { return completedDate; }
    public String getNote() { return note; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
