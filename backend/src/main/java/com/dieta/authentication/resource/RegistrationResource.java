package com.dieta.authentication.resource;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import com.dieta.authentication.dto.RegistrationRequest;
import com.dieta.authentication.service.RegistrationService;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth/register")
@Consumes(MediaType.APPLICATION_JSON)
public class RegistrationResource {
    @Inject
    Validator validator;

    @Inject
    RegistrationService registrationService;

    @POST
    @Blocking
    public Response register(RegistrationRequest request) {
        if (request == null || !validator.validate(request).isEmpty()
                || request.password().getBytes(StandardCharsets.UTF_8).length > 72
                || request.email().toLowerCase(Locale.ROOT).length() > 320) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        registrationService.register(request);
        return Response.accepted().build();
    }
}