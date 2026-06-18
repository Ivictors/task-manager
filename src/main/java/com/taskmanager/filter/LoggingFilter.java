package com.taskmanager.filter;

import jakarta.ws.rs.core.HttpHeaders;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;
import org.jboss.resteasy.reactive.server.spi.ResteasyReactiveContainerRequestContext;

// ──────────────────────────────────────────────────────────────
// Filtro de requisicao que LOG cada chamada a API.
//
// CONCEITO NOVO DO GUIA (secao "Request or response filters / Via annotations"):
// Usamos @ServerRequestFilter (anotacao do Quarkus REST) em vez de
// implements ContainerRequestFilter (Jakarta REST classico).
//
// Vantagens:
//   1. Nao precisa de @Provider
//   2. Metodo pode ser void (só logar) ou Optional<RestResponse> (abortar)
//   3. Suporta preMatching=true (antes do roteamento)
//   4. O filtro herda o thread do endpoint (@Blocking vs @NonBlocking)
// ──────────────────────────────────────────────────────────────
public class LoggingFilter {

    private static final Logger LOG = Logger.getLogger(LoggingFilter.class);

    // ─── Filtro executado ANTES do metodo do resource ───
    // Como o metodo retorna void, a requisicao sempre prossegue.
    // Se quiséssemos bloquear, retornariamos Optional.of(RestResponse.status(403)).
    @ServerRequestFilter
    public void logRequest(ResteasyReactiveContainerRequestContext requestContext) {
        // Extrai informacoes da requisicao
        String method = requestContext.getMethod();
        String path = requestContext.getUriInfo().getPath();
        String userAgent = requestContext.getHeaderString(HttpHeaders.USER_AGENT);

        // Loga a requisicao (formato: "GET /api/habits | Mozilla/5.0 ...")
        LOG.infof("%s %s | User-Agent: %s", method, path, userAgent != null ? userAgent : "unknown");
    }

    // ─── Exemplo de filtro pre-matching ───
    // Rodaria ANTES do roteamento (p/ modificar URI, etc.)
    // @ServerRequestFilter(preMatching = true)
    // public void preMatching(ResteasyReactiveContainerRequestContext ctx) {
    //     // raramente usado
    // }
}
