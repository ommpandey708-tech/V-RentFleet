package com.vrentfleet.backend.model;

/**
 * SUV subclass extending Vehicle.
 * Demonstrates Inheritance and Method Overriding.
 */
public class SUV extends Vehicle {
    private static final double SUV_SURCHARGE_MULTIPLIER = 1.10; // 10% heavy-utility surcharge

    public SUV(int vehicleId, String registrationNo, String brand, String modelName,
               double dailyRate, String fuelType, int seatingCapacity, String status) {
        super(vehicleId, registrationNo, brand, modelName, "SUV",
              dailyRate, fuelType, seatingCapacity, status);
    }

    @Override
    public double calculateRentalCharge(int days) {
        return (getDailyRate() * days) * SUV_SURCHARGE_MULTIPLIER;
    }

    @Override
    public String getCategoryDescription() {
        return "SUV (Spacious 7-seater utility vehicle with 10% SUV surcharge)";
    }
}
