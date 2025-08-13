package com.unicard.tickets.exception;

import com.unicard.tickets.service.exception.NoSeatsAvailableRuntime;

import javax.ws.rs.core.*;
import javax.ws.rs.ext.*;
import javax.ws.rs.Produces;

@Provider
@Produces(MediaType.APPLICATION_JSON)
public class NoSeatsAvailableMapper implements ExceptionMapper<NoSeatsAvailableRuntime> {
    @Override public Response toResponse(NoSeatsAvailableRuntime e) {
        java.time.Instant now = java.time.Instant.now();
        java.util.Map<String,Object> ts = new java.util.LinkedHashMap<>();
        ts.put("epochSecond", now.getEpochSecond());
        ts.put("nano", now.getNano());
        java.util.Map<String,Object> body = new java.util.LinkedHashMap<>();
        body.put("timestamp", ts);
        body.put("status", 409);
        body.put("message", "Conflict");
        body.put("details", java.util.Collections.singletonList(e.getMessage()));
        return Response.status(Response.Status.CONFLICT).entity(body).build();
    }
}
