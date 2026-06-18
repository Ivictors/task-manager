package com.taskmanager.dto;

// ──────────────────────────────────────────────────────────────
// Classes de marcacao para @JsonView.
//
// @JsonView permite controlar quais campos sao serializados
// em cada endpoint. Conceito do guia (secao "JsonView support").
//
// Uso:
//   - listagem → @JsonView(Views.Public.class)   → campos basicos
//   - detalhe  → @JsonView(Views.Detailed.class) → campos completos
// ──────────────────────────────────────────────────────────────
public class Views {

    // ─── View publica: campos basicos (listagem) ───
    public static class Public {}

    // ─── View detalhada: herda Public + acrescenta campos ───
    // Um campo anotado com @JsonView(Detailed.class) so aparece
    // quando a resposta usa a view Detailed (ou superior).
    public static class Detailed extends Public {}
}
