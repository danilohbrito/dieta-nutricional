package com.dieta.authentication.resource;

import java.nio.charset.StandardCharsets;

import org.jboss.logging.Logger;

import com.dieta.authentication.dto.PasswordResetConfirmation;
import com.dieta.authentication.dto.PasswordResetRequest;
import com.dieta.authentication.service.PasswordResetService;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth/password")
@Consumes(MediaType.APPLICATION_JSON)
public class PasswordResetResource {
    private static final Logger LOG = Logger.getLogger(PasswordResetResource.class);

    @Inject
    Validator validator;

    @Inject
    PasswordResetService passwordResetService;

    @POST
    @Path("/reset-request")
    @Blocking
    public Response request(PasswordResetRequest request) {
        if (request != null && validator.validate(request).isEmpty()) {
            try {
                passwordResetService.request(request.email());
            } catch (RuntimeException exception) {
                LOG.error("Password reset request failed");
            }
        }
        return Response.accepted().build();
    }

    @POST
    @Path("/reset")
    @Blocking
    public Response reset(PasswordResetConfirmation request) {
        if (request == null || !validator.validate(request).isEmpty()
                || request.password().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordResetService.reset(request.token(), request.password())) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        return Response.noContent().build();
    }
}