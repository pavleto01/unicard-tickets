package com.unicard.tickets.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.json.bind.annotation.JsonbTransient;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles",
        uniqueConstraints = @UniqueConstraint(name = "uk_vehicle_reg", columnNames = "registration_number"),
        indexes = @Index(name = "ix_vehicle_reg", columnList = "registration_number"))
public class Vehicle {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 32)
    @Column(name = "registration_number", nullable = false, length = 32)
    private String registrationNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private VehicleType type;

    @Positive
    @Column(nullable = false)
    private int capacity;

    @JsonbTransient
    @JsonIgnore
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<Ticket> tickets = new ArrayList<>();

    public Long getId() { return id; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public VehicleType getType() { return type; }
    public void setType(VehicleType type) { this.type = type; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public List<Ticket> getTickets() { return tickets; }

    public void addTicket(Ticket t) {
        tickets.add(t);
        t.setVehicle(this);
    }
    public void removeTicket(Ticket t) {
        tickets.remove(t);
        t.setVehicle(null);
    }

}
