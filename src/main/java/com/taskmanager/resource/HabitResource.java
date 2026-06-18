package com.taskmanager.resource;

import com.fasterxml.jackson.annotation.JsonView;
import com.taskmanager.dto.Views;
import com.taskmanager.dto.request.CreateHabitRequest;
import com.taskmanager.dto.request.HabitFilterParams;
import com.taskmanager.dto.request.UpdateHabitRequest;
import com.taskmanager.dto.response.HabitResponse;
import com.taskmanager.service.HabitService;
import io.smallrye.common.annotation.Blocking;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.resteasy.reactive.NoCache;

import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestResponse;

import java.net.URI;
import java.util.List;

@Path("/habits")
@Blocking
public class HabitResource {

    private final HabitService habitService;

    public HabitResource(HabitService habitService) {
        this.habitService = habitService;
    }

    @GET
    @NoCache
    @JsonView(Views.Public.class)
    public RestResponse<List<HabitResponse>> list(
            @BeanParam @Valid HabitFilterParams filtros
    ) {
        List<HabitResponse> habits = habitService.listAll(filtros.frequency());
        return RestResponse.ok(habits);
    }

    @GET
    @Path("/{id}")
    @JsonView(Views.Detailed.class)
    public RestResponse<HabitResponse> getById(@RestPath Long id) {
        HabitResponse habit = habitService.findById(id);
        return RestResponse.ok(habit);
    }

    @POST
    @RolesAllowed("user")
    public RestResponse<HabitResponse> create(
            @Valid CreateHabitRequest request,
            @Context UriInfo uriInfo
    ) {
        HabitResponse created = habitService.create(request);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.id().toString())
                .build();

        // ─── RestResponse.created(URI) recebe apenas URI (sem body) ───
        // Construimos manualmente: status 201 + Location header + body
        return RestResponse.ResponseBuilder
                .<HabitResponse>create(Response.Status.CREATED)
                .entity(created)
                .header("Location", location.toString())
                .header("X-Created", "true")
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("user")
    public RestResponse<HabitResponse> update(
            @RestPath Long id,
            @Valid UpdateHabitRequest request
    ) {
        HabitResponse updated = habitService.update(id, request);
        return RestResponse.ok(updated);
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("user")
    public RestResponse<Void> delete(@RestPath Long id) {
        habitService.delete(id);
        return RestResponse.noContent();
    }
}
