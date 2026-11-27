package com.dieta.personal.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.dieta.personal.dto.EnergyExpenditureRequest;
import com.dieta.personal.service.DailyEnergyCalculator;
import com.dieta.personal.service.PersonalDataService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/personal/energy-expenditure")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EnergyExpenditureResource {
    @Inject
    Validator validator;

    @Inject
    JsonWebToken jwt;

    @Inject
    PersonalDataService personalDataService;

    @POST
    @RolesAllowed("USER")
    public Response calculate(EnergyExpenditureRequest request) {
        if (request == null || !validator.validate(request).isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        UUID userId;
        try {
            userId = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        try {
            var resolvedRequest = DailyEnergyCalculator.applyPersonalData(
                    request, personalDataService.find(userId));
            return Response.ok(DailyEnergyCalculator.calculate(resolvedRequest)).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }
}