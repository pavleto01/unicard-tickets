package com.unicard.tickets.service.exception;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class AlreadyValidatedRuntime extends RuntimeException {
    public AlreadyValidatedRuntime(String m) { super(m); }
}