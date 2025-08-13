package com.unicard.tickets.service.exception;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class NoSeatsAvailableRuntime extends RuntimeException {
    public NoSeatsAvailableRuntime(String message) { super(message); }
}