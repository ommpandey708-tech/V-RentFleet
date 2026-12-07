package com.vrentfleet.backend.model;

import java.time.LocalDate;

/**
 * Rental entity representing a vehicle booking and its period/status.
 */
public class Rental {
    private int rentalId;
    private int vehicleId;
    private int customerId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualReturnDate;
    private String status; // ACTIVE, RETURNED, OVERDUE, CANCELLED

    private String vehicleInfo;
    private String customerName;

    public Rental() {
    }

    public Rental(int rentalId, int vehicleId, int customerId, LocalDate startDate,
                  LocalDate endDate, LocalDate actualReturnDate, String status) {
        this.rentalId = rentalId;
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.actualReturnDate = actualReturnDate;
        this.status = status;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public void setActualReturnDate(LocalDate actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getVehicleInfo() {
        return vehicleInfo;
    }

    public void setVehicleInfo(String vehicleInfo) {
        this.vehicleInfo = vehicleInfo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    @Override
    public String toString() {
        String ret = (actualReturnDate == null) ? "-" : actualReturnDate.toString();
        String veh = (vehicleInfo != null) ? vehicleInfo : ("Vehicle #" + vehicleId);
        String cust = (customerName != null) ? customerName : ("Customer #" + customerId);
        return String.format("[Rental #%d] %-24s | %-18s | %s to %s | Returned: %-10s | %s",
                rentalId, veh, cust, startDate, endDate, ret, status);
    }
}
