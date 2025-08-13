package com.unicard.tickets.service;

import com.unicard.tickets.domain.Vehicle;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

@Stateless
public class VehicleService {

    @PersistenceContext
    private EntityManager em;

    public Vehicle create(Vehicle v) {
        em.persist(v);
        return v;
    }

    public Vehicle find(Long id) {
        if (id == null) return null;
        return em.find(Vehicle.class, id);
    }

    public boolean existsByReg(String reg) {
        TypedQuery<Long> q = em.createQuery(
                "select count(v) from Vehicle v where v.registrationNumber = :reg", Long.class);
        q.setParameter("reg", reg);
        return q.getSingleResult() > 0;
    }
}
