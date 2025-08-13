package com.unicard.tickets.monitoring;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/logs")
@Produces(MediaType.APPLICATION_JSON)
public class LogsResource {

    @Inject
    AppLogBuffer log;

    @GET
    public List<String> last(@QueryParam("n") @DefaultValue("50") int n) {
        return log.last(Math.min(Math.max(n, 1), 200));
    }
}
