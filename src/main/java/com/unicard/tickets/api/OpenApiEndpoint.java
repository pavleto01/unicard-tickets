package com.unicard.tickets.api;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.InputStream;

@Path("/openapi")
public class OpenApiEndpoint {

    private static final String[] CANDIDATES = {
            "META-INF/openapi.yaml", "META-INF/openapi.yml", "META-INF/openapi.json",
            "openapi.yaml", "openapi.yml", "openapi.json"
    };

    private static InputStream find() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        for (String p : CANDIDATES) {
            InputStream in = cl.getResourceAsStream(p);
            if (in != null) return in;
        }
        throw new WebApplicationException("OpenAPI resource not found", 404);
    }

    @GET
    @Produces({"application/yaml","text/yaml","application/x-yaml", MediaType.APPLICATION_JSON})
    public Response getSpec() {
        InputStream in = find();
        String path = "unknown";
        for (String p : CANDIDATES) { if (OpenApiEndpoint.class.getClassLoader().getResource(p) != null) { path = p; break; } }
        String ct = path.endsWith(".json") ? MediaType.APPLICATION_JSON : "application/yaml";
        return Response.ok(in, ct).build();
    }
}
