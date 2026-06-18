package com.taskmanager.exception;

import com.taskmanager.dto.response.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.time.Instant;

// ──────────────────────────────────────────────────────────────
// Mapeador GLOBAL de excecoes (conceito do guia).
//
// Diferenca crucial: usamos @ServerExceptionMapper (do Quarkus REST)
// em vez de implements ExceptionMapper (Jakarta REST classico).
//
// Vantagens:
//   1. Nao precisa de @Provider — Quarkus descobre automaticamente
//   2. Metodos podem estar em qualquer classe (nao so em Resources)
//   3. Retorno tipado: RestResponse<ErrorResponse> (nao Response generico)
//   4. Suporte a async: RestResponse ou Uni<RestResponse>
//
// Colocamos em uma classe SEPARADA (nao dentro de Resource) para que
// os mapeadores sejam GLOBAIS — valem para toda a aplicacao.
// Conforme o guia: "exception mappers defined outside a REST endpoint
// class will be global".
// ──────────────────────────────────────────────────────────────
public class GlobalExceptionMapper {

    // ─── Trata ResourceNotFoundException → 404 ───
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                Response.Status.NOT_FOUND.getStatusCode(),
                ex.getMessage(),
                Instant.now()
        );
        return RestResponse.status(Response.Status.NOT_FOUND, error);
    }

    // ─── Trata erros de validacao (@NotBlank, @Size, etc) → 400 ───
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> handleValidation(ConstraintViolationException ex) {
        // Extrai a primeira mensagem de violacao (ou todas, se preferir)
        String message = ex.getConstraintViolations().stream()
                .findFirst()
                .map(v -> v.getMessage())
                .orElse("Erro de validacao");

        ErrorResponse error = new ErrorResponse(
                Response.Status.BAD_REQUEST.getStatusCode(),
                message,
                Instant.now()
        );
        return RestResponse.status(Response.Status.BAD_REQUEST, error);
    }

    // ─── Trata IllegalArgumentException → 400 ───
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorResponse error = new ErrorResponse(
                Response.Status.BAD_REQUEST.getStatusCode(),
                ex.getMessage(),
                Instant.now()
        );
        return RestResponse.status(Response.Status.BAD_REQUEST, error);
    }

    // ─── Trata QUALQUER outra excecao nao mapeada → 500 ───
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> handleGeneric(Exception ex) {
        ErrorResponse error = new ErrorResponse(
                Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                "Erro interno do servidor",
                Instant.now()
        );
        return RestResponse.status(Response.Status.INTERNAL_SERVER_ERROR, error);
    }
}
