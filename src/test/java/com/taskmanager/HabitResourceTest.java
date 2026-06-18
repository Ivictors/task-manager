package com.taskmanager;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;

import com.taskmanager.resource.HabitResource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

// ──────────────────────────────────────────────────────────────
// Testes de integracao para o recurso HabitResource.
//
// ANATOMIA DE UM TESTE REST:
//   given()          → prepara a requisicao (headers, auth, body)
//   .when()          → executa o verbo HTTP + endpoint
//   .then()          → valida a resposta (status, headers, body)
//
// @TestHTTPEndpoint vincula o path automaticamente (ex: /api/habits)
//
// @QuarkusTestResource(PostgresTestResource.class) sobe PostgreSQL
// real em container via Testcontainers (conforme sua escolha).
// ──────────────────────────────────────────────────────────────
@QuarkusTest
@TestHTTPEndpoint(HabitResource.class)                                         // ← /api/habits
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)                           // ← executa em ordem (para evitar conflitos)
@DisplayName("Testes do recurso de Habitos")
class HabitResourceTest {

    // ════════════════════════════════════════════════════════════
    // TESTE: Listar todos os habitos (GET /api/habits)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(1)
    @DisplayName("GET /api/habits → 200 + lista com dados do import.sql")
    void testListAll() {
        given()
                .when().get()
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                // Verifica que veio uma lista (nao vazia — import.sql tem dados)
                .body("$.size()", greaterThanOrEqualTo(3))
                // Verifica campos da view Public (id, name, frequency)
                .body("[0].id", notNullValue())
                .body("[0].name", notNullValue())
                .body("[0].frequency", notNullValue())
                // Verifica que campos Detailed NAO estao na listagem
                .body("[0].description", nullValue());
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Listar com filtro por frequencia (GET /api/habits?frequency=DIARIO)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(2)
    @DisplayName("GET /api/habits?frequency=DIARIO → 200 + so habitos diarios")
    void testListFilteredByFrequency() {
        given()
                .when()
                .queryParam("frequency", "DIARIO")
                .get()
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                // Todos os itens devem ser DIARIO
                .body("frequency", everyItem(equalTo("DIARIO")));
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Buscar por ID existente (GET /api/habits/1)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(3)
    @DisplayName("GET /api/habits/1 → 200 + dados completos")
    void testGetByIdFound() {
        given()
                .when()
                .pathParam("id", 1)
                .get("/{id}")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("name", notNullValue())
                // No detalhe, description DEVE aparecer (Detailed view)
                .body("description", notNullValue())
                .body("frequency", notNullValue())
                .body("active", notNullValue())
                .body("createdAt", notNullValue())
                .body("updatedAt", notNullValue());
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Buscar por ID inexistente (GET /api/habits/999)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(4)
    @DisplayName("GET /api/habits/999 → 404 + ErrorResponse")
    void testGetByIdNotFound() {
        given()
                .when()
                .pathParam("id", 999)
                .get("/{id}")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("status", equalTo(404))
                .body("message", containsString("Habit not found"));
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Criar habito sem autenticacao (POST /api/habits)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(5)
    @DisplayName("POST /api/habits (sem auth) → 401")
    void testCreateWithoutAuth() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "name": "Novo habito",
                            "frequency": "DIARIO"
                        }
                        """)
                .when()
                .post()
                .then()
                .statusCode(401);                                             // ← nao autorizado
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Criar habito com autenticacao (POST /api/habits)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(6)
    @DisplayName("POST /api/habits (auth) → 201 + Location header")
    void testCreateWithAuth() {
        given()
                .auth().preemptive().basic("user", "user123")               // ← Basic Auth
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "name": "Estudar Quarkus",
                            "description": "Estudar REST com Quarkus todo dia",
                            "frequency": "DIARIO"
                        }
                        """)
                .when()
                .post()
                .then()
                .statusCode(201)                                             // ← Created
                .header("Location", notNullValue())                          // ← header de localizacao
                .header("X-Created", equalTo("true"))                        // ← header customizado
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("name", equalTo("Estudar Quarkus"))
                .body("frequency", equalTo("DIARIO"));
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Criar habito com dados invalidos (POST /api/habits)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(7)
    @DisplayName("POST /api/habits com name vazio → 400")
    void testCreateValidationError() {
        given()
                .auth().preemptive().basic("user", "user123")
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "name": "",
                            "frequency": "DIARIO"
                        }
                        """)
                .when()
                .post()
                .then()
                .statusCode(400);
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Atualizar habito (PUT /api/habits/{id})
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(8)
    @DisplayName("PUT /api/habits/1 → 200 + dados atualizados")
    void testUpdate() {
        given()
                .auth().preemptive().basic("user", "user123")
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "name": "Beber 3L de agua",
                            "frequency": "DIARIO"
                        }
                        """)
                .when()
                .pathParam("id", 1)
                .put("/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo("Beber 3L de agua"));
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Deletar habito (DELETE /api/habits/{id})
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(9)
    @DisplayName("DELETE /api/habits/2 → 204 No Content")
    void testDelete() {
        given()
                .auth().preemptive().basic("user", "user123")
                .when()
                .pathParam("id", 2)
                .delete("/{id}")
                .then()
                .statusCode(204);                                            // ← No Content
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Verificar que apos deletar, o habito some da listagem
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(10)
    @DisplayName("GET /api/habits → habito 2 nao deve estar na lista")
    void testListAfterDelete() {
        given()
                .when()
                .get()
                .then()
                .statusCode(200)
                // Nenhum item deve ter id = 2 (foi soft-deletado)
                .body("id", not(hasItem(2)));
    }
}
