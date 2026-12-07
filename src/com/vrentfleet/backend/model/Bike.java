package com.vrentfleet.backend.model;

/**
 * Bike subclass extending Vehicle.
 * Demonstrates Inheritance and Method Overriding.
 */
public class Bike extends Vehicle {
    private static final double HELMET_GEAR_FEE = 100.0;

    public Bike(int vehicleId, String registrationNo, String brand, String modelName,
                double dailyRate, String fuelType, int seatingCapacity, String status) {
        super(vehicleId, registrationNo, brand, modelName, "BIKE",
              dailyRate, fuelType, seatingCapacity, status);
    }

    @Override
    public double calculateRentalCharge(int days) {
        return (getDailyRate() * days) + HELMET_GEAR_FEE;
    }

    @Override
    public String getCategoryDescription() {
        return "Bike (Two-wheeler with Rs. 100 flat helmet & gear fee)";
    }
}
