package com.unicard.tickets.monitoring;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/metrics")
@Produces(MediaType.APPLICATION_JSON)
public class MetricsResource {

    @PersistenceContext
    EntityManager em;

    @GET
    public Response metrics() {
        Map<String, Object> m = new HashMap<>();
        Number totalTickets   = (Number) em.createQuery("select count(t) from Ticket t").getSingleResult();
        Number validatedTickets = (Number) em.createQuery("select count(t) from Ticket t where t.validated = true").getSingleResult();
        Number vehicles       = (Number) em.createQuery("select count(v) from Vehicle v").getSingleResult();

        m.put("totalTickets", totalTickets.longValue());
        m.put("validatedTickets", validatedTickets.longValue());
        m.put("vehicles", vehicles.longValue());
        return Response.ok(m).build();
    }
}
