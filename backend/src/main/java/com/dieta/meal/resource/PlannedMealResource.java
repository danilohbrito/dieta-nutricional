package com.dieta.meal.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.dieta.meal.dto.PlannedMealItemRequest;
import com.dieta.meal.dto.PlannedMealRequest;
import com.dieta.meal.service.PlannedMealService;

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

@Path("/meal-plans/{planId}/meals")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("USER")
public class PlannedMealResource {
    @Inject
    JsonWebToken jwt;

    @Inject
    Validator validator;

    @Inject
    PlannedMealService plannedMealService;

    @GET
    public Response list(@PathParam("planId") String planId) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            var meals = plannedMealService.listMeals(userId, UUID.fromString(planId));
            return meals == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.ok(meals).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @POST
    public Response addMeal(@PathParam("planId") String planId, PlannedMealRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            var meal = plannedMealService.addMeal(userId, UUID.fromString(planId), request);
            return meal == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.status(Response.Status.CREATED).entity(meal).build();
        } catch (IllegalStateException exception) {
            return Response.status(Response.Status.CONFLICT).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @GET
    @Path("/{mealId}")
    public Response findMeal(@PathParam("planId") String planId,
            @PathParam("mealId") String mealId) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            var meal = plannedMealService.findMeal(userId, UUID.fromString(planId), UUID.fromString(mealId));
            return meal == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.ok(meal).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @POST
    @Path("/{mealId}/items")
    public Response addItem(@PathParam("planId") String planId,
            @PathParam("mealId") String mealId, PlannedMealItemRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            var item = plannedMealService.addItem(userId, UUID.fromString(planId),
                    UUID.fromString(mealId), request);
            return item == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.status(Response.Status.CREATED).entity(item).build();
        } catch (IllegalStateException exception) {
            return Response.status(Response.Status.CONFLICT).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @PUT
    @Path("/{mealId}")
    public Response updateMeal(@PathParam("planId") String planId,
            @PathParam("mealId") String mealId, PlannedMealRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            var meal = plannedMealService.updateMeal(userId, UUID.fromString(planId), UUID.fromString(mealId), request);
            return meal == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.ok(meal).build();
        } catch (IllegalStateException exception) {
            return Response.status(Response.Status.CONFLICT).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @DELETE
    @Path("/{mealId}")
    public Response deleteMeal(@PathParam("planId") String planId,
            @PathParam("mealId") String mealId) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            boolean deleted = plannedMealService.deleteMeal(userId, UUID.fromString(planId), UUID.fromString(mealId));
            return deleted
                    ? Response.noContent().build()
                    : Response.status(Response.Status.NOT_FOUND).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @PUT
    @Path("/{mealId}/items/{itemId}")
    public Response updateItem(@PathParam("planId") String planId,
            @PathParam("mealId") String mealId, @PathParam("itemId") String itemId,
            PlannedMealItemRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            var item = plannedMealService.updateItem(userId, UUID.fromString(planId),
                    UUID.fromString(mealId), UUID.fromString(itemId), request);
            return item == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.ok(item).build();
        } catch (IllegalStateException exception) {
            return Response.status(Response.Status.CONFLICT).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @DELETE
    @Path("/{mealId}/items/{itemId}")
    public Response deleteItem(@PathParam("planId") String planId,
            @PathParam("mealId") String mealId, @PathParam("itemId") String itemId) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            boolean deleted = plannedMealService.deleteItem(userId, UUID.fromString(planId),
                    UUID.fromString(mealId), UUID.fromString(itemId));
            return deleted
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
