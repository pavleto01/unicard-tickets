package com.unicard.tickets.api.security;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.util.*;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class ApiKeyFilter implements ContainerRequestFilter {

    private static final String HEADER = "X-API-Key";

    private static final String EXPECTED =
            Optional.ofNullable(System.getProperty("api.key"))
                    .orElseGet(() -> Optional.ofNullable(System.getenv("API_KEY"))
                            .orElse("dev-key"));

    private static final Set<String> PUBLIC_PATHS;
    static {
        Set<String> s = new HashSet<>();
        s.add("health");
        s.add("metrics");
        s.add("openapi");
        s.add("openapi-ui");
        PUBLIC_PATHS = Collections.unmodifiableSet(s);
    }

    @Override
    public void filter(ContainerRequestContext ctx) {
        if ("OPTIONS".equalsIgnoreCase(ctx.getMethod())) return;

        String path = ctx.getUriInfo().getPath();
        int slash = path.indexOf('/');
        String first = (slash >= 0) ? path.substring(0, slash) : path;

        if (PUBLIC_PATHS.contains(first)) return;

        String provided = ctx.getHeaderString(HEADER);
        if (!EXPECTED.equals(provided)) {
            Map<String,Object> ts = new LinkedHashMap<>();
            java.time.Instant now = java.time.Instant.now();
            ts.put("epochSecond", now.getEpochSecond());
            ts.put("nano", now.getNano());

            Map<String,Object> body = new LinkedHashMap<>();
            body.put("timestamp", ts);
            body.put("status", 401);
            body.put("message", "Unauthorized");
            body.put("details", Collections.singletonList("Missing or invalid " + HEADER));

            ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .type(MediaType.APPLICATION_JSON_TYPE)
                    .entity(body)
                    .build());
        }
    }
}
