package com.vrentfleet.backend.exception;

/**
 * Custom checked exception thrown when a vehicle is rented or under maintenance.
 */
public class VehicleNotAvailableException extends Exception {
    public VehicleNotAvailableException(String message) {
        super(message);
    }
}
