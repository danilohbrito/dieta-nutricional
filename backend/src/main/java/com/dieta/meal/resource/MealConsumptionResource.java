package com.dieta.meal.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.dieta.meal.dto.MealConsumptionConfirmationRequest;
import com.dieta.meal.service.MealConsumptionService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/meals/consumption")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("USER")
public class MealConsumptionResource {
    @Inject
    JsonWebToken jwt;

    @Inject
    Validator validator;

    @Inject
    MealConsumptionService mealConsumptionService;

    @PUT
    public Response confirm(MealConsumptionConfirmationRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            var result = mealConsumptionService.confirm(userId, request.consumptionDate(),
                    request.mealType(), request.notes());
            return result == null
                    ? Response.status(Response.Status.UNAUTHORIZED).build()
                    : Response.ok().build();
        } catch (IllegalStateException exception) {
            return Response.status(Response.Status.CONFLICT).build();
        }
    }

    @POST
    @Path("/close-past")
    public Response closePast() {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        return Response.ok(mealConsumptionService.closePastPendingForUser(userId)).build();
    }

    private UUID authenticatedUserId() {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return null;
        }
    }
}
