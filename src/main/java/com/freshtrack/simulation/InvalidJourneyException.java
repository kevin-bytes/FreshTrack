package com.freshtrack.simulation;

/**
 * Thrown when a journey, leg, batch or scenario is set up with invalid data
 * (empty journey, non-positive hours, missing batch, unknown type name, and so on).
 * Unchecked, so callers are not forced to catch it.
 */
public class InvalidJourneyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidJourneyException(String message) {
        super(message);
    }

    public InvalidJourneyException(String message, Throwable cause) {
        super(message, cause);
    }
}
