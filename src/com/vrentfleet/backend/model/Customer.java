package com.vrentfleet.backend.model;

/**
 * Customer entity representing a registered renter.
 */
public class Customer {
    private int customerId;
    private String fullName;
    private String phone;
    private String email;
    private String licenseNo;
    private String address;

    public Customer() {
    }

    public Customer(int customerId, String fullName, String phone, String email,
                    String licenseNo, String address) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.licenseNo = licenseNo;
        this.address = address;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public void setLicenseNo(String licenseNo) {
        this.licenseNo = licenseNo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return String.format("[%d] %-18s | Phone: %-12s | License: %-16s | Email: %-22s | %s",
                customerId, fullName, phone, licenseNo, email, address);
    }
}
