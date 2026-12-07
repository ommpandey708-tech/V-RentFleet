package com.vrentfleet.backend.exception;

/**
 * Custom checked exception thrown when booking dates, duration, or state are invalid.
 */
public class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}
