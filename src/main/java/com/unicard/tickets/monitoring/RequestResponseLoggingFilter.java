package com.unicard.tickets.monitoring;

import javax.inject.Inject;
import javax.ws.rs.container.*;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.Provider;
import java.io.IOException;

@Provider
public class RequestResponseLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    @Inject
    AppLogBuffer log;

    @Override
    public void filter(ContainerRequestContext req) throws IOException {
        log.add("REQ " + req.getMethod() + " " + req.getUriInfo().getRequestUri());
    }

    @Override
    public void filter(ContainerRequestContext req, ContainerResponseContext res) throws IOException {
        log.add("RES " + req.getMethod() + " " + req.getUriInfo().getRequestUri() + " -> " + res.getStatus());
    }
}
