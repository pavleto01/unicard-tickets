package com.unicard.tickets.service;

import com.unicard.tickets.domain.Ticket;
import com.unicard.tickets.domain.Vehicle;
import com.unicard.tickets.service.exception.AlreadyValidatedRuntime;
import com.unicard.tickets.service.exception.EntityNotFoundRuntime;
import com.unicard.tickets.service.exception.NoSeatsAvailableRuntime;

import javax.ejb.Stateless;
import javax.persistence.*;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Stateless
public class TicketService {

    @PersistenceContext
    private EntityManager em;

    public Ticket issue(Vehicle vehicle, String passengerName) {
        if (vehicle == null || vehicle.getId() == null) {
            throw new IllegalArgumentException("Vehicle must be provided with a valid id");
        }
        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name must not be blank");
        }

        Vehicle v = em.find(Vehicle.class, vehicle.getId(), LockModeType.PESSIMISTIC_WRITE);
        if (v == null) {
            throw new EntityNotFoundRuntime("Vehicle not found: " + vehicle.getId());
        }

        long active = em.createQuery(
                        "select count(t) from Ticket t " +
                                "where t.vehicle.id = :vid and t.validated = false", Long.class)
                .setParameter("vid", v.getId())
                .getSingleResult();

        if (active >= v.getCapacity()) {
            throw new NoSeatsAvailableRuntime("No seats available for vehicle " + v.getRegistrationNumber());
        }

        Ticket t = new Ticket();
        t.setVehicle(v);
        t.setPassengerName(passengerName.trim());
        t.setCode(UUID.randomUUID().toString());
        t.setIssuedAt(Instant.now());

        em.persist(t);
        return t;
    }

    public Ticket findByCode(String code) {
        if (code == null || code.isEmpty()) return null;
        TypedQuery<Ticket> q = em.createQuery(
                "select t from Ticket t join fetch t.vehicle where t.code = :code", Ticket.class);
        q.setParameter("code", code);
        q.setMaxResults(1);
        List<Ticket> list = q.getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    public Ticket validate(String code) {
        Ticket t = findByCode(code);
        if (t == null) {
            throw new EntityNotFoundRuntime("Ticket not found: " + code);
        }
        if (t.isValidated()) {
            throw new AlreadyValidatedRuntime("Ticket already validated");
        }
        t.setValidated(true);
        t.setValidatedAt(Instant.now());
        em.flush();
        return t;
    }

    public List<Ticket> listByVehicle(Long vehicleId, Boolean validated, int page, int size) {
        Objects.requireNonNull(vehicleId, "vehicleId");
        if (page < 0 || size <= 0) throw new IllegalArgumentException("Invalid page/size");

        String jpql = "select t from Ticket t where t.vehicle.id = :vid"
                + (validated != null ? " and t.validated = :val" : "")
                + " order by t.issuedAt desc";

        TypedQuery<Ticket> q = em.createQuery(jpql, Ticket.class)
                .setParameter("vid", vehicleId)
                .setFirstResult(page * size)
                .setMaxResults(size);

        if (validated != null) q.setParameter("val", validated);
        return q.getResultList();
    }
}
