package com.unicard.tickets.api;

import com.unicard.tickets.domain.Ticket;
import com.unicard.tickets.domain.Vehicle;
import com.unicard.tickets.dto.VehicleCreateRequest;
import com.unicard.tickets.dto.VehicleResponse;
import com.unicard.tickets.service.TicketService;
import com.unicard.tickets.service.VehicleService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.List;

@Path("/vehicles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VehicleResource {

    @Inject
    TicketService ticketService;
    @Inject VehicleService vehicleService;

    @POST
    public Response create(@Valid VehicleCreateRequest req, @Context UriInfo uri) {
        if (vehicleService.existsByReg(req.registrationNumber)) {
            throw new WebApplicationException("Vehicle with registration exists",
                    Response.Status.CONFLICT);
        }
        Vehicle v = new Vehicle();
        v.setRegistrationNumber(req.registrationNumber);
        v.setType(req.type);
        v.setCapacity(req.capacity);
        v = vehicleService.create(v);

        URI location = uri.getAbsolutePathBuilder().path(String.valueOf(v.getId())).build();
        return Response.created(location).entity(v).build();
    }

    @GET
    @Path("/{id}")
    public VehicleResponse get(@PathParam("id") Long id) {
        Vehicle v = vehicleService.find(id);
        if (v == null) throw new javax.ws.rs.NotFoundException("Vehicle not found: " + id);

        VehicleResponse resp = new VehicleResponse();
        resp.id = v.getId();
        resp.registrationNumber = v.getRegistrationNumber();
        resp.type = v.getType();
        resp.capacity = v.getCapacity();
        return resp;
    }

    @GET
    @Path("/{id}/tickets")
    public List<Ticket> listTickets(
            @PathParam("id") Long vehicleId,
            @QueryParam("validated") Boolean validated,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {

        if (vehicleService.find(vehicleId) == null) {
            throw new javax.ws.rs.NotFoundException("Vehicle not found: " + vehicleId);
        }
        return ticketService.listByVehicle(vehicleId, validated, page, size);
    }
}
