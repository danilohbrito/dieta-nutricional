package com.dieta.authentication.resource;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import com.dieta.authentication.dto.LoginRequest;
import com.dieta.authentication.service.LoginAttemptService;
import com.dieta.authentication.service.LoginService;

import io.smallrye.common.annotation.Blocking;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth/login")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class LoginResource {
    @Inject
    Validator validator;

    @Inject
    LoginService loginService;

    @Inject
    RoutingContext routingContext;

    @POST
    @Blocking
    @PermitAll
    public Response login(LoginRequest request) {
        if (request == null || !validator.validate(request).isEmpty()
                || request.password().getBytes(StandardCharsets.UTF_8).length > 72
                || request.email().toLowerCase(Locale.ROOT).length() > 320) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        String ipAddress = routingContext.request().connection().remoteAddress().host();
        LoginService.Outcome outcome = loginService.login(ipAddress, request);
        if (outcome.result() == LoginAttemptService.Result.BLOCKED) {
            return Response.status(429).build();
        }
        if (outcome.result() != LoginAttemptService.Result.SUCCEEDED) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        return Response.ok(outcome.response()).header("Cache-Control", "no-store").build();
    }
}