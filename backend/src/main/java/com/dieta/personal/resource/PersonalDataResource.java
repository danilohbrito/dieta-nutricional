package com.dieta.personal.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.dieta.personal.dto.PersonalDataRequest;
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

@Path("/personal/data")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("USER")
public class PersonalDataResource {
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

        var personalData = personalDataService.find(userId);
        return personalData == null
                ? Response.status(Response.Status.NOT_FOUND).build()
                : Response.ok(personalData).header("Cache-Control", "no-store").build();
    }

    @PUT
    public Response save(PersonalDataRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        var result = personalDataService.save(userId, request);
        if (result == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        return Response.ok(result).header("Cache-Control", "no-store").build();
    }

    private UUID authenticatedUserId() {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return null;
        }
    }
}
