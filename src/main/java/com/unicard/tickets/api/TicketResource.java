package com.unicard.tickets.api;

import com.unicard.tickets.domain.Ticket;
import com.unicard.tickets.domain.Vehicle;
import com.unicard.tickets.dto.TicketIssueRequest;
import com.unicard.tickets.dto.TicketResponse;
import com.unicard.tickets.service.exception.AlreadyValidatedRuntime;
import com.unicard.tickets.service.exception.EntityNotFoundRuntime;
import com.unicard.tickets.service.TicketService;
import com.unicard.tickets.service.VehicleService;
import org.eclipse.microprofile.openapi.annotations.Operation;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

@Path("/tickets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TicketResource {

    @Inject TicketService ticketService;
    @Inject VehicleService vehicleService;

    @POST
    @Operation(summary = "Issue a ticket", description = "Creates a ticket for a vehicle and passenger")
    public Response issue(@Valid TicketIssueRequest req, @Context UriInfo uri) {
        Vehicle v = vehicleService.find(req.vehicleId);
        if (v == null) throw new NotFoundException("Vehicle not found: " + req.vehicleId);

        Ticket t = ticketService.issue(v, req.passengerName);
        java.net.URI location = uri.getAbsolutePathBuilder().path(String.valueOf(t.getId())).build();
        return Response.created(location).entity(TicketResponse.from(t)).build();
    }


    @POST
    @Path("/{code}/validate")
    @Operation(summary = "Validate a ticket")
    public Response validate(@PathParam("code") String code) {
        try {
            Ticket t = ticketService.validate(code);
            return Response.ok(TicketResponse.from(t)).build();
        } catch (EntityNotFoundRuntime e) {
            throw new javax.ws.rs.NotFoundException(e.getMessage());
        } catch (AlreadyValidatedRuntime e) {
            throw new javax.ws.rs.WebApplicationException(e.getMessage(), Response.Status.CONFLICT);
        } catch (javax.persistence.OptimisticLockException e) {
            throw new javax.ws.rs.WebApplicationException("Ticket already validated", Response.Status.CONFLICT);
        }
    }

}
