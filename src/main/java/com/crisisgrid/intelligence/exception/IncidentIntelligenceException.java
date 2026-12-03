package com.crisisgrid.intelligence.exception;

public class IncidentIntelligenceException extends RuntimeException {
    public IncidentIntelligenceException(String message) {
        super(message);

    }

    public IncidentIntelligenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
