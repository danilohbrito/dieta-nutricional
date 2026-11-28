package com.dieta.personal.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.dieta.personal.dto.TimezoneRecord;
import com.dieta.personal.dto.TimezoneRequest;
import com.dieta.personal.service.PersonalDataService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/personal/timezone")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("USER")
public class TimezoneResource {
    @Inject
    JsonWebToken jwt;

    @Inject
    Validator validator;

    @Inject
    PersonalDataService personalDataService;

    @GET
    public Response find() {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        String timezone = personalDataService.findTimezone(userId);
        if (timezone == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        return Response.ok(new TimezoneRecord(timezone)).header("Cache-Control", "no-store").build();
    }

    @PUT
    public Response save(TimezoneRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        if (!personalDataService.saveTimezone(userId, request.timezone())) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        String timezone = personalDataService.findTimezone(userId);
        return Response.ok(new TimezoneRecord(timezone)).header("Cache-Control", "no-store").build();
    }

    private UUID authenticatedUserId() {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return null;
        }
    }
}
