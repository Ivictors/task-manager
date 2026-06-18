package com.taskmanager.entity;

import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.PasswordType;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ──────────────────────────────────────────────────────────────
// Entidade JPA que representa um USUARIO para autenticacao.
//
// As anotacoes @UserDefinition, @Username, @Password, @Roles
// sao do Quarkus Security JPA — elas vinculam esta entidade ao
// mecanismo de autenticacao do Quarkus (Basic Auth).
//
// Fluxo:
//   1. Usuario envia request com header Authorization: Basic base64(login:senha)
//   2. Quarkus consulta esta entidade no banco
//   3. Compara a senha (aqui: CLEAR para aprendizado; em producao: PBKDF2/BCrypt)
//   4. Se valido, preenche o SecurityContext com as roles
// ──────────────────────────────────────────────────────────────
@Entity
@Table(name = "app_user")
@UserDefinition                                                         // ← vincula ao framework de seguranca
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ─── Login do usuario (identificador unico) ───
    @Username                                                           // ← marca como campo de "login"
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // ─── Senha (em texto plano para aprendizado) ───
    // @Password(PasswordType.CLEAR) = comparacao direta sem hash.
    // Em producao: @Password(PasswordType.PBKDF2) ou BCrypt.
    @Password(value = PasswordType.CLEAR)                              // ← marca como campo de "senha"
    @Column(nullable = false, length = 100)
    private String password;

    // ─── Roles (papeis) separados por virgula ───
    // Ex: "user" ou "user,admin"
    @Roles                                                              // ← marca como campo de "papeis"
    @Column(nullable = false, length = 50)
    private String role;

    protected User() {}

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // ─── Getters ───
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
}
