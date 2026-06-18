package com.taskmanager;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;

import com.taskmanager.resource.LogResource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

// ──────────────────────────────────────────────────────────────
// Testes de integracao para Logs de conclusao de Habitos.
//
// Rotas testadas:
//   GET    /api/habits/{id}/logs
//   POST   /api/habits/{id}/logs (autenticado)
//   PATCH  /api/habits/{id}/toggle (autenticado)
//   DELETE /api/logs/{id} (autenticado)
// ──────────────────────────────────────────────────────────────
@QuarkusTest
@TestHTTPEndpoint(LogResource.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Testes de Logs de Conclusao")
class LogResourceTest {

    // ════════════════════════════════════════════════════════════
    // TESTE: Listar logs de um habito (GET /api/habits/1/logs)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(1)
    @DisplayName("GET /api/habits/1/logs → 200 + logs do import.sql")
    void testListLogs() {
        given()
                .when()
                .pathParam("id", 1)
                .get("/{id}/logs")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                // import.sql tem 2 logs para o habito 1
                .body("$.size()", greaterThanOrEqualTo(2))
                .body("[0].habitId", equalTo(1))
                .body("[0].completedDate", notNullValue());
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Listar logs de habito inexistente (GET /api/habits/999/logs)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(2)
    @DisplayName("GET /api/habits/999/logs → 404")
    void testListLogsHabitNotFound() {
        given()
                .when()
                .pathParam("id", 999)
                .get("/{id}/logs")
                .then()
                .statusCode(404);
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Listar logs com filtro de data (GET /api/habits/1/logs?startDate=...&endDate=...)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(3)
    @DisplayName("GET /api/habits/1/logs?startDate=... → 200 + filtrados")
    void testListLogsWithDateFilter() {
        // Usamos uma data passada para garantir que encontra
        given()
                .when()
                .pathParam("id", 1)
                .queryParam("startDate", "2020-01-01")
                .queryParam("endDate", "2099-12-31")
                .get("/{id}/logs")
                .then()
                .statusCode(200)
                .body("$.size()", greaterThanOrEqualTo(1));
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Criar log sem autenticacao (POST /api/habits/1/logs)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(4)
    @DisplayName("POST /api/habits/1/logs (sem auth) → 401")
    void testCreateLogWithoutAuth() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "note": "Concluido com sucesso"
                        }
                        """)
                .when()
                .pathParam("id", 1)
                .post("/{id}/logs")
                .then()
                .statusCode(401);
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Criar log com autenticacao (POST /api/habits/1/logs)
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(5)
    @DisplayName("POST /api/habits/1/logs (auth) → 201 + Location header")
    void testCreateLogWithAuth() {
        given()
                .auth().preemptive().basic("user", "user123")
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "note": "Log criado no teste"
                        }
                        """)
                .when()
                .pathParam("id", 1)
                .post("/{id}/logs")
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("id", notNullValue())
                .body("habitId", equalTo(1))
                .body("note", equalTo("Log criado no teste"));
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Toggle hoje (PATCH /api/habits/3/toggle) — deve criar log
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(6)
    @DisplayName("PATCH /api/habits/3/toggle → 201 (marcado como feito hoje)")
    void testToggleOn() {
        given()
                .auth().preemptive().basic("user", "user123")
                .when()
                .pathParam("id", 3)
                .patch("/{id}/toggle")
                .then()
                .statusCode(201);                                            // ← criou novo log
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Toggle novamente (PATCH /api/habits/3/toggle) — deve remover log
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(7)
    @DisplayName("PATCH /api/habits/3/toggle → 204 (desmarcado)")
    void testToggleOff() {
        given()
                .auth().preemptive().basic("user", "user123")
                .when()
                .pathParam("id", 3)
                .patch("/{id}/toggle")
                .then()
                .statusCode(204);                                            // ← removeu o log
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Deletar log (DELETE /api/logs/{id})
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(8)
    @DisplayName("DELETE /api/logs/1 → 204")
    void testDeleteLog() {
        given()
                .auth().preemptive().basic("user", "user123")
                .when()
                .pathParam("id", 1)
                .delete("/logs/{id}")
                .then()
                .statusCode(204);
    }

    // ════════════════════════════════════════════════════════════
    // TESTE: Verificar que o log foi removido
    // ════════════════════════════════════════════════════════════
    @Test
    @Order(9)
    @DisplayName("GET /api/habits/1/logs → log 1 nao deve estar na lista")
    void testListAfterDeleteLog() {
        given()
                .when()
                .pathParam("id", 1)
                .get("/{id}/logs")
                .then()
                .statusCode(200)
                // Nenhum log deve ter id = 1
                .body("id", not(hasItem(1)));
    }
}
