package com.unicard.tickets.dto;

import com.unicard.tickets.domain.VehicleType;

public class VehicleResponse {
    public Long id;
    public String registrationNumber;
    public VehicleType type;
    public int capacity;
}
