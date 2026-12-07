package com.vrentfleet.backend.service;

import com.vrentfleet.backend.dao.BillingDAO;
import com.vrentfleet.backend.dao.CustomerDAO;
import com.vrentfleet.backend.dao.RentalDAO;
import com.vrentfleet.backend.dao.VehicleDAO;
import com.vrentfleet.backend.exception.InvalidBookingException;
import com.vrentfleet.backend.exception.ResourceNotFoundException;
import com.vrentfleet.backend.exception.VehicleNotAvailableException;
import com.vrentfleet.backend.model.Bill;
import com.vrentfleet.backend.model.Customer;
import com.vrentfleet.backend.model.Rental;
import com.vrentfleet.backend.model.Vehicle;
import com.vrentfleet.backend.util.FileReceiptHelper;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Service layer coordinating Vehicle, Customer, Rental, and Billing logic.
 * Demonstrates: Custom Exception Handling, Method Overloading, Polymorphism, and Synchronization.
 */
public class FleetService {
    private static final double GST_RATE = 0.05;
    private static final double LATE_FEE_MULTIPLIER = 1.5;

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RentalDAO rentalDAO = new RentalDAO();
    private final BillingDAO billingDAO = new BillingDAO();

    // Method Overloading #1: Book starting today for N days
    public synchronized int bookVehicle(int vehicleId, int customerId, int days)
            throws SQLException, ResourceNotFoundException, VehicleNotAvailableException, InvalidBookingException {
        if (days <= 0) {
            throw new InvalidBookingException("Rental duration must be at least 1 day.");
        }
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(days);
        return bookVehicle(vehicleId, customerId, start, end);
    }

    // Method Overloading #2: Book with explicit start and end dates
    public synchronized int bookVehicle(int vehicleId, int customerId, LocalDate startDate, LocalDate endDate)
            throws SQLException, ResourceNotFoundException, VehicleNotAvailableException, InvalidBookingException {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new InvalidBookingException("End date must be after start date.");
        }

        Vehicle vehicle = vehicleDAO.getVehicleById(vehicleId);
        if (vehicle == null) {
            throw new ResourceNotFoundException("Vehicle with ID " + vehicleId + " not found.");
        }
        if (!"AVAILABLE".equalsIgnoreCase(vehicle.getStatus())) {
            throw new VehicleNotAvailableException(
                    vehicle.getBrand() + " " + vehicle.getModelName() + " is currently " + vehicle.getStatus() + ".");
        }

        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer with ID " + customerId + " not found.");
        }

        Rental rental = new Rental();
        rental.setVehicleId(vehicleId);
        rental.setCustomerId(customerId);
        rental.setStartDate(startDate);
        rental.setEndDate(endDate);

        int rentalId = rentalDAO.createRentalTransaction(rental);
        if (rentalId <= 0) {
            throw new VehicleNotAvailableException("Vehicle could not be booked (already taken).");
        }

        FileReceiptHelper.logActivity(String.format(
                "BOOKED Rental #%d | Vehicle #%d (%s %s) -> Customer #%d (%s)",
                rentalId, vehicleId, vehicle.getBrand(), vehicle.getModelName(), customerId, customer.getFullName()));
        return rentalId;
    }

    public void extendRental(int rentalId, int extraDays)
            throws SQLException, ResourceNotFoundException, InvalidBookingException {
        if (extraDays <= 0) {
            throw new InvalidBookingException("Extra days must be greater than 0.");
        }
        Rental rental = rentalDAO.getRentalById(rentalId);
        if (rental == null) {
            throw new ResourceNotFoundException("Rental #" + rentalId + " not found.");
        }
        if ("RETURNED".equalsIgnoreCase(rental.getStatus()) || "CANCELLED".equalsIgnoreCase(rental.getStatus())) {
            throw new InvalidBookingException("Cannot extend a rental that is already " + rental.getStatus() + ".");
        }
        LocalDate newEnd = rental.getEndDate().plusDays(extraDays);
        rentalDAO.extendRentalEndDate(rentalId, newEnd);
        FileReceiptHelper.logActivity("EXTENDED Rental #" + rentalId + " new end date: " + newEnd);
    }

    public Bill returnVehicleAndGenerateBill(int rentalId, double discountPercent, String paymentMethod)
            throws SQLException, ResourceNotFoundException, InvalidBookingException, IOException {
        Rental rental = rentalDAO.getRentalById(rentalId);
        if (rental == null) {
            throw new ResourceNotFoundException("Rental #" + rentalId + " not found.");
        }
        if ("RETURNED".equalsIgnoreCase(rental.getStatus())) {
            throw new InvalidBookingException("Rental #" + rentalId + " is already returned.");
        }
        if (discountPercent < 0 || discountPercent > 50) {
            throw new InvalidBookingException("Discount percentage must be between 0% and 50%.");
        }

        Vehicle vehicle = vehicleDAO.getVehicleById(rental.getVehicleId());
        Customer customer = customerDAO.getCustomerById(rental.getCustomerId());

        LocalDate returnDate = LocalDate.now();
        int bookedDays = (int) Math.max(1, ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate()));
        long lateDays = Math.max(0, ChronoUnit.DAYS.between(rental.getEndDate(), returnDate));

        double baseAmount = vehicle.calculateRentalCharge(bookedDays);
        double lateFee = lateDays * (vehicle.getDailyRate() * LATE_FEE_MULTIPLIER);
        double discountAmount = baseAmount * (discountPercent / 100.0);
        double taxable = Math.max(0, baseAmount + lateFee - discountAmount);
        double taxAmount = taxable * GST_RATE;
        double totalAmount = taxable + taxAmount;

        rentalDAO.completeReturnTransaction(rentalId, vehicle.getVehicleId(), returnDate);

        String method = (paymentMethod == null || paymentMethod.isEmpty()) ? "PENDING" : paymentMethod.toUpperCase();
        String payStatus = "PENDING".equals(method) ? "UNPAID" : "PAID";

        Bill bill = new Bill();
        bill.setRentalId(rentalId);
        bill.setRentalDays(bookedDays);
        bill.setBaseAmount(roundTwoDecimals(baseAmount));
        bill.setLateFee(roundTwoDecimals(lateFee));
        bill.setDiscountAmount(roundTwoDecimals(discountAmount));
        bill.setTaxAmount(roundTwoDecimals(taxAmount));
        bill.setTotalAmount(roundTwoDecimals(totalAmount));
        bill.setPaymentMethod(method);
        bill.setPaymentStatus(payStatus);

        int billId = billingDAO.saveBill(bill);
        bill.setBillId(billId);

        rental.setActualReturnDate(returnDate);
        rental.setStatus("RETURNED");
        FileReceiptHelper.exportReceipt(bill, rental, vehicle, customer);

        FileReceiptHelper.logActivity(String.format(
                "RETURNED Rental #%d | Bill #%d | Total: Rs. %.2f | %s (%s)",
                rentalId, billId, bill.getTotalAmount(), payStatus, method));

        return bill;
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
