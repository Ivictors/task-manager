package com.taskmanager.exception;

// ──────────────────────────────────────────────────────────────
// Excecao personalizada para recurso nao encontrado (404).
//
// Vantagem: podemos lancar esta excecao de qualquer lugar (service,
// resource) e o GlobalExceptionMapper a trata centralizadamente.
// ──────────────────────────────────────────────────────────────
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final Long resourceId;

    public ResourceNotFoundException(String resourceName, Long resourceId) {
        // Mensagem padrao: "Habit not found with id: 5"
        super(resourceName + " not found with id: " + resourceId);
        this.resourceName = resourceName;
        this.resourceId = resourceId;
    }

    public String getResourceName() { return resourceName; }
    public Long getResourceId() { return resourceId; }
}
