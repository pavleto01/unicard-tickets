package com.unicard.tickets.dto;

import com.unicard.tickets.domain.VehicleType;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class VehicleCreateRequest {
    @NotBlank @Size(max = 32)
    public String registrationNumber;
    @NotNull
    public VehicleType type;
    @Min(1)
    public int capacity;
}
