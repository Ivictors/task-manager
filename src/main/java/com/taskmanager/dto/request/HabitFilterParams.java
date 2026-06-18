package com.taskmanager.dto.request;

import com.taskmanager.entity.Frequency;
import org.jboss.resteasy.reactive.RestQuery;

// ──────────────────────────────────────────────────────────────
// Record que AGRUPA parametros de consulta (query params) para
// a listagem de habitos.
//
// CONCEITO NOVO DO GUIA (secao "Grouping parameters in a custom class"):
// Em vez de declarar varios parametros no metodo do Resource,
// agrupamos tudo em um record + @BeanParam.
//
// Usamos @RestQuery (do Quarkus REST) em vez de @QueryParam (Jakarta).
// Vantagem: nao precisamos passar o nome — ele usa o nome do campo.
// ──────────────────────────────────────────────────────────────
public record HabitFilterParams(

    @RestQuery                                                                 // ← anotacao Quarkus REST (vs @QueryParam)
    Frequency frequency

) {}
