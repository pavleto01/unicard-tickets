package com.unicard.tickets.infra;

import javax.enterprise.context.ApplicationScoped;
import java.time.Instant;

@ApplicationScoped
public class AppInfo {
    private final Instant startedAt = Instant.now();
    public Instant getStartedAt() { return startedAt; }
}
