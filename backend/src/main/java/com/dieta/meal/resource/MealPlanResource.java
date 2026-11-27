package com.dieta.meal.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.dieta.meal.dto.MealPlanRequest;
import com.dieta.meal.service.MealPlanService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/meal-plans")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("USER")
public class MealPlanResource {
    @Inject
    JsonWebToken jwt;

    @Inject
    Validator validator;

    @Inject
    MealPlanService mealPlanService;

    @GET
    public Response list() {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        return Response.ok(mealPlanService.list(userId)).build();
    }

    @GET
    @Path("/{id}")
    public Response find(@PathParam("id") String id) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            var result = mealPlanService.find(userId, UUID.fromString(id));
            return result == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.ok(result).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @POST
    public Response create(MealPlanRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            var result = mealPlanService.save(userId, request);
            return result == null
                    ? Response.status(Response.Status.UNAUTHORIZED).build()
                    : Response.status(Response.Status.CREATED).entity(result).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") String id, MealPlanRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            var result = mealPlanService.update(userId, UUID.fromString(id), request);
            return result == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.ok(result).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") String id) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            return mealPlanService.delete(userId, UUID.fromString(id))
                    ? Response.noContent().build()
                    : Response.status(Response.Status.NOT_FOUND).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    private UUID authenticatedUserId() {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return null;
        }
    }
}
