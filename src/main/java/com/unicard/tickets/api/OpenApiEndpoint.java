package com.unicard.tickets.api;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@Path("/openapi")
public class OpenApiEndpoint {

    private static String readResource(String path) {
        try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(path);
             Scanner s = new Scanner(is, StandardCharsets.UTF_8.name()).useDelimiter("\\A")) {
            return s.hasNext() ? s.next() : "";
        } catch (Exception e) {
            throw new WebApplicationException("OpenAPI resource not found: " + path, 404);
        }
    }

    @GET
    @Produces("application/yaml")
    public Response getYaml() {
        String yaml = readResource("META-INF/openapi.yaml");
        return Response.ok(yaml).build();
    }
}
