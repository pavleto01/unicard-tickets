package com.unicard.tickets.api.logging;

import javax.annotation.Priority;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.core.Context;
import javax.ws.rs.ext.Provider;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Adds/propagates X-Request-ID, measures latency, logs a single line per request.
 * Java 8 compatible (no Set.of/Map.of).
 */
@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class CorrelationFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOG = Logger.getLogger(CorrelationFilter.class.getName());

    @Context
    private HttpServletRequest http;

    private static final String PROP_CID = "cid";
    private static final String PROP_T0NANO = "t0";

    @Override
    public void filter(ContainerRequestContext req) {
        String cid = req.getHeaderString("X-Request-ID");
        if (cid == null || cid.trim().isEmpty()) {
            cid = UUID.randomUUID().toString();
        }
        req.setProperty(PROP_CID, cid);

        req.setProperty(PROP_T0NANO, System.nanoTime());
    }

    @Override
    public void filter(ContainerRequestContext req, ContainerResponseContext res) {
        long t0 = (long) req.getProperty(PROP_T0NANO);
        long durMs = (System.nanoTime() - t0) / 1_000_000L;

        String cid = (String) req.getProperty(PROP_CID);
        res.getHeaders().putSingle("X-Request-ID", cid);
        res.getHeaders().putSingle("X-Response-Time-ms", String.valueOf(durMs));

        String method = req.getMethod();
        String uri = req.getUriInfo().getRequestUri().toString();
        int status = res.getStatus();
        String remote = (http != null ? http.getRemoteAddr() : "-");

        String line = String.format("cid=%s remote=%s %s %s %d %dms",
                cid, remote, method, uri, status, durMs);
        LOG.info(line);
    }
}
