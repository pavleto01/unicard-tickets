package com.unicard.tickets.dto;

import java.time.Instant;
import java.util.List;

public class ErrorResponse {
    public Instant timestamp = Instant.now();
    public int status;
    public String message;
    public List<String> details;

    public ErrorResponse() {}
    public ErrorResponse(int status, String message, List<String> details) {
        this.status = status; this.message = message; this.details = details;
    }
}
