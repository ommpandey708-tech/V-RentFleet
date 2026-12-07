package com.vrentfleet.backend.model;

/**
 * Sedan subclass extending Vehicle.
 * Demonstrates Inheritance and Method Overriding.
 */
public class Sedan extends Vehicle {
    private static final double COMFORT_INSURANCE_FEE = 200.0;

    public Sedan(int vehicleId, String registrationNo, String brand, String modelName,
                 double dailyRate, String fuelType, int seatingCapacity, String status) {
        super(vehicleId, registrationNo, brand, modelName, "SEDAN",
              dailyRate, fuelType, seatingCapacity, status);
    }

    @Override
    public double calculateRentalCharge(int days) {
        return (getDailyRate() * days) + COMFORT_INSURANCE_FEE;
    }

    @Override
    public String getCategoryDescription() {
        return "Sedan (Comfortable 4-door car with Rs. 200 flat comfort/insurance fee)";
    }
}
