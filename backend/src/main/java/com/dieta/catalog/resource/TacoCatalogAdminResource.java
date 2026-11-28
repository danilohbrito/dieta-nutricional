package com.dieta.catalog.resource;

import java.io.IOException;
import java.io.InputStream;

import com.dieta.catalog.importer.TacoCatalogImportService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/catalog/admin/import/taco")
@Consumes(MediaType.APPLICATION_OCTET_STREAM)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMIN")
public class TacoCatalogAdminResource {
    @Inject
    TacoCatalogImportService importService;

    @POST
    public Response importTaco(InputStream input,
            @HeaderParam("X-Source-Reference") String sourceReference) {
        String reference = sourceReference == null || sourceReference.isBlank()
                ? "upload"
                : sourceReference.trim();

        try {
            var result = importService.importStream(input, reference);
            return Response.ok(result).build();
        } catch (IOException | IllegalArgumentException exception) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ImportError(exception.getMessage()))
                    .build();
        }
    }

    public record ImportError(String message) {
    }
}
