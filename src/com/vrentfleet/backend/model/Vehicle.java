package com.vrentfleet.backend.model;

/**
 * Abstract base class representing a general Vehicle in V-RentFleet.
 * Demonstrates: Encapsulation (private fields + getters/setters),
 * Abstraction (abstract class + implements Billable), and Inheritance base.
 */
public abstract class Vehicle implements Billable {
    private int vehicleId;
    private String registrationNo;
    private String brand;
    private String modelName;
    private String vehicleType; // SEDAN, SUV, HATCHBACK, BIKE
    private double dailyRate;
    private String fuelType;
    private int seatingCapacity;
    private String status; // AVAILABLE, RENTED, MAINTENANCE

    public Vehicle() {
    }

    public Vehicle(int vehicleId, String registrationNo, String brand, String modelName,
                   String vehicleType, double dailyRate, String fuelType,
                   int seatingCapacity, String status) {
        this.vehicleId = vehicleId;
        this.registrationNo = registrationNo;
        this.brand = brand;
        this.modelName = modelName;
        this.vehicleType = vehicleType;
        this.dailyRate = dailyRate;
        this.fuelType = fuelType;
        this.seatingCapacity = seatingCapacity;
        this.status = status;
    }

    // Abstract method: every subclass must provide its own description
    public abstract String getCategoryDescription();

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public void setSeatingCapacity(int seatingCapacity) {
        this.seatingCapacity = seatingCapacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("[%d] %-9s | %-10s %-12s | Reg: %-10s | Rs. %.2f/day | %-6s | Seats: %d | %s",
                vehicleId, vehicleType, brand, modelName, registrationNo,
                dailyRate, fuelType, seatingCapacity, status);
    }
}
