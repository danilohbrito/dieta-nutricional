package com.dieta.catalog.resource;

import java.util.UUID;

import com.dieta.catalog.service.FoodCatalogService;

import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/catalog/foods")
@Produces(MediaType.APPLICATION_JSON)
public class FoodCatalogResource {
    @Inject
    FoodCatalogService catalogService;

    @GET
    @PermitAll
    public Response search(@QueryParam("name") String name,
            @QueryParam("category") String category) {
        return Response.ok(catalogService.search(name, category)).build();
    }

    @GET
    @Path("/{id}")
    @PermitAll
    public Response find(@PathParam("id") String id) {
        try {
            var item = catalogService.find(UUID.fromString(id));
            return item == null
                    ? Response.status(Response.Status.NOT_FOUND).build()
                    : Response.ok(item).build();
        } catch (IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }
}
