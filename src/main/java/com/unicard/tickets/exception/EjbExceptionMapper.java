package com.unicard.tickets.exception;

import javax.ejb.EJBException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class EjbExceptionMapper implements ExceptionMapper<EJBException> {

    @Override
    public Response toResponse(javax.ejb.EJBException e) {
        Throwable root = root(e);
        if (root instanceof javax.ws.rs.NotFoundException ||
                root instanceof javax.persistence.NoResultException ||
                root instanceof javax.persistence.EntityNotFoundException) {
            return error(404, "Not Found", "Entity not found");
        }
        if (root instanceof javax.validation.ConstraintViolationException) {
            return error(400, "Validation failed", root.getMessage());
        }
        return error(500, "Internal error", "EJBException");
    }

    private static Throwable root(Throwable t) {
        Throwable p = t;
        while (p.getCause() != null) p = p.getCause();
        return p;
    }
    private static Response error(int status, String msg, String detail) {
        java.time.Instant now = java.time.Instant.now();
        java.util.Map<String,Object> payload = new java.util.LinkedHashMap<>();
        java.util.Map<String,Object> ts = new java.util.LinkedHashMap<>();
        ts.put("epochSecond", now.getEpochSecond());
        ts.put("nano", now.getNano());
        payload.put("timestamp", ts);
        payload.put("status", status);
        payload.put("message", msg);
        payload.put("details", java.util.Collections.singletonList(detail));
        return Response.status(status).entity(payload).build();
    }
}