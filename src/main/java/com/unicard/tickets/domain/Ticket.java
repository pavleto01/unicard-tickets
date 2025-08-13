package com.unicard.tickets.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.json.bind.annotation.JsonbTransient;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.Instant;

@Entity
@Table(name = "tickets",
        uniqueConstraints = @UniqueConstraint(name = "uk_ticket_code", columnNames = "code"),
        indexes = {
                @Index(name = "ix_ticket_code", columnList = "code"),
                @Index(name = "ix_ticket_validated", columnList = "validated"),
                @Index(name = "ix_ticket_issuedAt", columnList = "issuedAt")
        })
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 40)
    private String code;

    @NotBlank @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String passengerName;

    @NotNull
    @Column(nullable = false)
    private Instant issuedAt;

    @Column(nullable = false)
    private boolean validated = false;

    private Instant validatedAt;

    @Version
    private long version;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ticket_vehicle"))
    @JsonbTransient
    @JsonIgnore
    private Vehicle vehicle;

    @PrePersist
    void prePersist() {
        if (code == null || code.isEmpty()) code = java.util.UUID.randomUUID().toString();
        if (issuedAt == null) issuedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public Instant getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }
    public boolean isValidated() { return validated; }
    public void setValidated(boolean validated) { this.validated = validated; }
    public Instant getValidatedAt() { return validatedAt; }
    public void setValidatedAt(Instant validatedAt) { this.validatedAt = validatedAt; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
}
