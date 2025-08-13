package com.unicard.tickets.service.exception;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class EntityNotFoundRuntime extends RuntimeException {
    public EntityNotFoundRuntime(String m) { super(m); }
}