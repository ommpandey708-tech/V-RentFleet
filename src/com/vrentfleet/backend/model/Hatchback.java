package com.vrentfleet.backend.model;

/**
 * Hatchback subclass extending Vehicle.
 * Demonstrates Inheritance and Method Overriding.
 */
public class Hatchback extends Vehicle {

    public Hatchback(int vehicleId, String registrationNo, String brand, String modelName,
                     double dailyRate, String fuelType, int seatingCapacity, String status) {
        super(vehicleId, registrationNo, brand, modelName, "HATCHBACK",
              dailyRate, fuelType, seatingCapacity, status);
    }

    @Override
    public double calculateRentalCharge(int days) {
        double base = getDailyRate() * days;
        if (days >= 3) {
            return base * 0.95;
        }
        return base;
    }

    @Override
    public String getCategoryDescription() {
        return "Hatchback (Compact city car with 5% discount on 3+ day rentals)";
    }
}
