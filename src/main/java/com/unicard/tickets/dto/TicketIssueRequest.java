package com.unicard.tickets.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class TicketIssueRequest {
    @NotNull
    public Long vehicleId;
    @NotBlank
    public String passengerName;
}
