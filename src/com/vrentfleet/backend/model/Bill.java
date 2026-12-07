package com.vrentfleet.backend.model;

import java.time.LocalDateTime;

/**
 * Bill entity representing calculated rental charges and payment status.
 */
public class Bill {
    private int billId;
    private int rentalId;
    private int rentalDays;
    private double baseAmount;
    private double lateFee;
    private double discountAmount;
    private double taxAmount;
    private double totalAmount;
    private String paymentMethod; // CASH, CARD, UPI, PENDING
    private String paymentStatus; // PAID, UNPAID
    private LocalDateTime generatedAt;

    public Bill() {
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    public void setRentalDays(int rentalDays) {
        this.rentalDays = rentalDays;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(double baseAmount) {
        this.baseAmount = baseAmount;
    }

    public double getLateFee() {
        return lateFee;
    }

    public void setLateFee(double lateFee) {
        this.lateFee = lateFee;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    @Override
    public String toString() {
        return String.format("[Bill #%d] Rental #%d | Days: %d | Base: Rs. %.2f | Late: Rs. %.2f | Disc: Rs. %.2f | Tax: Rs. %.2f | TOTAL: Rs. %.2f | %s (%s)",
                billId, rentalId, rentalDays, baseAmount, lateFee, discountAmount,
                taxAmount, totalAmount, paymentStatus, paymentMethod);
    }
}
