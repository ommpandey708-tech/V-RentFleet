package com.vrentfleet.backend.exception;

/**
 * Custom checked exception thrown when a requested Vehicle, Customer, Rental, or Bill ID is not found.
 */
public class ResourceNotFoundException extends Exception {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
