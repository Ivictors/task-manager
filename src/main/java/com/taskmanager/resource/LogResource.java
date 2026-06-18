package com.taskmanager.resource;

import com.taskmanager.dto.request.CreateLogRequest;
import com.taskmanager.dto.response.LogResponse;
import com.taskmanager.service.LogService;
import io.smallrye.common.annotation.Blocking;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestQuery;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.ResponseStatus;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@Path("/habits")
@Blocking
public class LogResource {

    private final LogService logService;

    public LogResource(LogService logService) {
        this.logService = logService;
    }

    @GET
    @Path("/{id}/logs")
    public RestResponse<List<LogResponse>> listLogs(
            @RestPath Long id,
            @RestQuery LocalDate startDate,
            @RestQuery LocalDate endDate
    ) {
        List<LogResponse> logs = logService.listByHabit(id, startDate, endDate);
        return RestResponse.ok(logs);
    }

    @POST
    @Path("/{id}/logs")
    @RolesAllowed("user")
    @ResponseStatus(201)
    public RestResponse<LogResponse> createLog(
            @RestPath Long id,
            @Valid CreateLogRequest request,
            @Context UriInfo uriInfo
    ) {
        LogResponse created = logService.create(id, request);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.id().toString())
                .build();

        return RestResponse.ResponseBuilder
                .<LogResponse>create(Response.Status.CREATED)
                .entity(created)
                .header("Location", location.toString())
                .build();
    }

    @PATCH
    @Path("/{id}/toggle")
    @RolesAllowed("user")
    public RestResponse<LogResponse> toggleToday(@RestPath Long id) {
        LogResponse result = logService.toggleToday(id);

        if (result == null) {
            return RestResponse.noContent();
        }

        return RestResponse.ResponseBuilder
                .<LogResponse>create(Response.Status.CREATED)
                .entity(result)
                .header("Location", "/api/habits/" + id + "/logs")
                .build();
    }

    @DELETE
    @Path("/logs/{id}")
    @RolesAllowed("user")
    public RestResponse<Void> deleteLog(@RestPath Long id) {
        logService.deleteLog(id);
        return RestResponse.noContent();
    }
}
