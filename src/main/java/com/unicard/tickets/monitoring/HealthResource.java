package com.unicard.tickets.monitoring;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthResource {

    @PersistenceContext
    private EntityManager em;

    @GET
    public Response health() {
        try {
            em.createNativeQuery("SELECT 1").getSingleResult();
            return Response.ok("{\"status\":\"UP\",\"db\":\"OK\"}").build();
        } catch (Exception e) {
            return Response.status(503)
                    .entity("{\"status\":\"DOWN\",\"db\":\"FAIL\"}")
                    .build();
        }
    }
}
