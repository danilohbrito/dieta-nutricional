package com.dieta.personal.resource;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.dieta.personal.dto.EnergyExpenditureRequest;
import com.dieta.personal.service.DailyEnergyService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/personal/energy-expenditure/daily")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("USER")
public class DailyEnergyResource {
    @Inject
    JsonWebToken jwt;

    @Inject
    Validator validator;

    @Inject
    DailyEnergyService dailyEnergyService;

    @PUT
    public Response save(EnergyExpenditureRequest request) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        try {
            return Response.ok(dailyEnergyService.save(userId, request)).header("Cache-Control", "no-store").build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @GET
    @Path("/{date}")
    public Response find(@PathParam("date") String date) {
        UUID userId = authenticatedUserId();
        if (userId == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            return dailyEnergyService.find(userId, LocalDate.parse(date))
                    .map(record -> Response.ok(record).header("Cache-Control", "no-store").build())
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
        } catch (DateTimeParseException exception) {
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