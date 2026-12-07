package com.vrentfleet.backend.model;

/**
 * Interface demonstrating Abstraction in Core Java.
 * Any entity that can calculate a rental charge implements Billable.
 */
public interface Billable {
    double calculateRentalCharge(int days);
}
