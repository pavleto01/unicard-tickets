package com.unicard.tickets.exception;

import com.unicard.tickets.dto.ErrorResponse;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Collections;

@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable t) {
        if (t instanceof WebApplicationException) {
            Response r = ((WebApplicationException) t).getResponse();
            return Response.status(r.getStatus())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse(r.getStatus(), t.getMessage(), Collections.emptyList()))
                    .build();
        }
        t.printStackTrace();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(500, "Internal error", Collections.singletonList(t.getClass().getSimpleName())))
                .build();
    }
}

