package com.taskmanager.entity;

// ──────────────────────────────────────────────────────────────
// Enum que define a frequencia de repeticao de um habito.
// Usamos enum Java simples — o Hibernate mapeia para VARCHAR no banco.
// ──────────────────────────────────────────────────────────────
public enum Frequency {

    // ─── O habito deve ser cumprido todo dia ───
    DIARIO,

    // ─── O habito deve ser cumprido toda semana ───
    SEMANAL,

    // ─── O habito deve ser cumprido todo mes ───
    MENSAL
}
