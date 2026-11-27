package com.dieta.authentication.resource;

import com.dieta.authentication.dto.ConfirmationRequest;
import com.dieta.authentication.service.EmailConfirmationService;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth/confirm-email")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EmailConfirmationResource {
    @Inject
    EmailConfirmationService confirmationService;

    @POST
    @Blocking
    public Response confirm(ConfirmationRequest request) {
        if (request == null || !confirmationService.confirm(request.token())) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        return Response.noContent().build();
    }
}