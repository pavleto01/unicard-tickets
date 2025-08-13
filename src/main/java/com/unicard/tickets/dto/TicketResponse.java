package com.unicard.tickets.dto;

import com.unicard.tickets.domain.Ticket;
import com.unicard.tickets.domain.Vehicle;
import java.time.Instant;

public class TicketResponse {
    public Long id;
    public String code;
    public String passengerName;
    public Instant issuedAt;
    public boolean validated;
    public Instant validatedAt;
    public VehicleRef vehicle;

    public static class VehicleRef {
        public Long id;
        public String registrationNumber;
        public String type;
        public int capacity;
    }

    public static TicketResponse from(Ticket t) {
        TicketResponse r = new TicketResponse();
        r.id = t.getId();
        r.code = t.getCode();
        r.passengerName = t.getPassengerName();
        r.issuedAt = t.getIssuedAt();
        r.validated = t.isValidated();
        r.validatedAt = t.getValidatedAt();

        Vehicle v = t.getVehicle();
        VehicleRef ref = new VehicleRef();
        ref.id = v.getId();
        ref.registrationNumber = v.getRegistrationNumber();
        ref.type = v.getType().name();
        ref.capacity = v.getCapacity();
        r.vehicle = ref;

        return r;
    }
}
