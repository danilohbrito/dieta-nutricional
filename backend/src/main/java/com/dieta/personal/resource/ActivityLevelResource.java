package com.dieta.personal.resource;

import java.util.List;

import com.dieta.personal.service.ActivityLevelOptions;
import com.dieta.personal.service.ActivityLevelOptions.Option;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/personal/activity-levels")
@Produces(MediaType.APPLICATION_JSON)
public class ActivityLevelResource {
    @GET
    @PermitAll
    public List<Option> list() {
        return ActivityLevelOptions.all();
    }
}