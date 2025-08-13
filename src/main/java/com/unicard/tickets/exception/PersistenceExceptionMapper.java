package com.unicard.tickets.exception;

import com.unicard.tickets.dto.ErrorResponse;

import javax.persistence.PersistenceException;
import javax.ws.rs.core.*;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Collections;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {
    @Override
    public Response toResponse(PersistenceException ex) {
        ErrorResponse err = new ErrorResponse(409, "Conflict (persistence)", Collections.singletonList(ex.getClass().getSimpleName()));
        return Response.status(Response.Status.CONFLICT).type(MediaType.APPLICATION_JSON).entity(err).build();
    }
}
