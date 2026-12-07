package com.vrentfleet.frontend;

import com.vrentfleet.backend.dao.BillingDAO;
import com.vrentfleet.backend.dao.CustomerDAO;
import com.vrentfleet.backend.dao.RentalDAO;
import com.vrentfleet.backend.dao.VehicleDAO;
import com.vrentfleet.backend.exception.InvalidBookingException;
import com.vrentfleet.backend.exception.ResourceNotFoundException;
import com.vrentfleet.backend.exception.VehicleNotAvailableException;
import com.vrentfleet.backend.model.Bike;
import com.vrentfleet.backend.model.Bill;
import com.vrentfleet.backend.model.Customer;
import com.vrentfleet.backend.model.Hatchback;
import com.vrentfleet.backend.model.Rental;
import com.vrentfleet.backend.model.SUV;
import com.vrentfleet.backend.model.Sedan;
import com.vrentfleet.backend.model.Vehicle;
import com.vrentfleet.backend.service.FleetService;
import com.vrentfleet.backend.thread.RentalMonitorThread;
import com.vrentfleet.backend.util.DBConnection;
import com.vrentfleet.backend.util.FileReceiptHelper;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Frontend Entry Point for V-RentFleet - Vehicle Rental & Fleet Management System.
 * Menu-driven Command-Line Interface (CLI).
 */
public class Main {
    private static final VehicleDAO vehicleDAO = new VehicleDAO();
    private static final CustomerDAO customerDAO = new CustomerDAO();
    private static final RentalDAO rentalDAO = new RentalDAO();
    private static final BillingDAO billingDAO = new BillingDAO();
    private static final FleetService fleetService = new FleetService();
    private static final RentalMonitorThread monitorThread = new RentalMonitorThread();

    public static void main(String[] args) {
        System.out.println("======================================================");
        System.out.println("   V-RENTFLEET : VEHICLE RENTAL & FLEET MANAGEMENT    ");
        System.out.println("======================================================");

        if (!verifyDatabaseConnection()) {
            System.out.println("Please fix database/db.properties / MySQL setup (see docs/MYSQL_WORKBENCH_SETUP.md) and restart.");
            return;
        }

        monitorThread.start();
        FileReceiptHelper.logActivity("V-RentFleet application started.");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputHelper.readInt("Select an option: ");
            try {
                switch (choice) {
                    case 1:
                        vehicleManagementMenu();
                        break;
                    case 2:
                        customerManagementMenu();
                        break;
                    case 3:
                        rentalManagementMenu();
                        break;
                    case 4:
                        fleetManagementMenu();
                        break;
                    case 5:
                        billingAndPaymentMenu();
                        break;
                    case 6:
                        showAdminDashboard();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please choose 0-6.");
                }
            } catch (SQLException e) {
                System.out.println("[Database Error] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }

        monitorThread.stopMonitor();
        FileReceiptHelper.logActivity("V-RentFleet application closed.");
        System.out.println("Thank you for using V-RentFleet. Goodbye!");
    }

    private static boolean verifyDatabaseConnection() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("[OK] Connected to MySQL database successfully.");
            return true;
        } catch (SQLException e) {
            System.out.println("[DB Connection Failed] " + e.getMessage());
            return false;
        }
    }

    private static void printMainMenu() {
        System.out.println("\n------------------- MAIN MENU -------------------");
        int overdue = monitorThread.getCurrentOverdueCount();
        if (overdue > 0) {
            System.out.println("[ALERT] Overdue Rentals Detected: " + overdue);
        }
        System.out.println("1. Vehicle Management");
        System.out.println("2. Customer Management");
        System.out.println("3. Rental Management");
        System.out.println("4. Fleet Management");
        System.out.println("5. Billing & Payments");
        System.out.println("6. Admin Dashboard");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------------------");
    }

    // ==================== 1. VEHICLE MANAGEMENT ====================
    private static void vehicleManagementMenu() throws SQLException {
        System.out.println("\n--- Vehicle Management ---");
        System.out.println("1. Add New Vehicle (Sedan / SUV / Hatchback / Bike)");
        System.out.println("2. View All Vehicles");
        System.out.println("3. Search Vehicles by Type");
        System.out.println("4. Search Vehicles by Max Daily Rate");
        System.out.println("5. Update Vehicle Rate / Status");
        System.out.println("6. Delete Vehicle");
        System.out.println("0. Back");

        int ch = InputHelper.readInt("Choose: ");
        switch (ch) {
            case 1:
                addVehicleFlow();
                break;
            case 2:
                printVehicles(vehicleDAO.getAllVehicles());
                break;
            case 3:
                String type = InputHelper.readString("Enter type (SEDAN/SUV/HATCHBACK/BIKE): ");
                printVehicles(vehicleDAO.searchVehicles(type));
                break;
            case 4:
                double maxRate = InputHelper.readDouble("Enter maximum daily rate (Rs.): ");
                printVehicles(vehicleDAO.searchVehicles(maxRate));
                break;
            case 5:
                int vid = InputHelper.readInt("Enter Vehicle ID to update: ");
                double newRate = InputHelper.readDouble("New daily rate (Rs.): ");
                String newStatus = InputHelper.readString("New status (AVAILABLE/RENTED/MAINTENANCE): ");
                if (vehicleDAO.updateVehicleDetails(vid, newRate, newStatus)) {
                    System.out.println("Vehicle updated successfully.");
                } else {
                    System.out.println("Vehicle ID not found.");
                }
                break;
            case 6:
                int delId = InputHelper.readInt("Enter Vehicle ID to delete: ");
                if (vehicleDAO.deleteVehicle(delId)) {
                    System.out.println("Vehicle deleted.");
                } else {
                    System.out.println("Vehicle ID not found.");
                }
                break;
            default:
                break;
        }
    }

    private static void addVehicleFlow() throws SQLException {
        System.out.println("Select Vehicle Type: 1. Sedan  2. SUV  3. Hatchback  4. Bike");
        int t = InputHelper.readInt("Type choice (1-4): ");
        String regNo = InputHelper.readString("Registration No (e.g. MH12XY9999): ").toUpperCase();
        String brand = InputHelper.readString("Brand (e.g. Honda, Toyota, Maruti): ");
        String model = InputHelper.readString("Model Name (e.g. City, Fortuner, Swift): ");
        double rate = InputHelper.readDouble("Daily Rate (Rs.): ");
        String fuel = InputHelper.readString("Fuel Type (Petrol/Diesel/CNG/EV): ");
        int seats = InputHelper.readInt("Seating Capacity: ");

        Vehicle vehicle;
        switch (t) {
            case 1:
                vehicle = new Sedan(0, regNo, brand, model, rate, fuel, seats, "AVAILABLE");
                break;
            case 2:
                vehicle = new SUV(0, regNo, brand, model, rate, fuel, seats, "AVAILABLE");
                break;
            case 3:
                vehicle = new Hatchback(0, regNo, brand, model, rate, fuel, seats, "AVAILABLE");
                break;
            case 4:
                vehicle = new Bike(0, regNo, brand, model, rate, fuel, seats, "AVAILABLE");
                break;
            default:
                System.out.println("Invalid type. Defaulting to Sedan.");
                vehicle = new Sedan(0, regNo, brand, model, rate, fuel, seats, "AVAILABLE");
        }

        int newId = vehicleDAO.addVehicle(vehicle);
        System.out.println("Added! New Vehicle ID: " + newId + " -> " + vehicle.getCategoryDescription());
        FileReceiptHelper.logActivity("Added vehicle #" + newId + " (" + regNo + ")");
    }

    private static void printVehicles(List<Vehicle> vehicles) {
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles found.");
            return;
        }
        System.out.println("\n--- Vehicle List (" + vehicles.size() + ") ---");
        for (Vehicle v : vehicles) {
            System.out.println(v);
        }
    }

    // ==================== 2. CUSTOMER MANAGEMENT ====================
    private static void customerManagementMenu() throws SQLException {
        System.out.println("\n--- Customer Management ---");
        System.out.println("1. Register New Customer");
        System.out.println("2. View All Customers");
        System.out.println("3. Search Customer (Name / Phone / License)");
        System.out.println("4. Update Customer Contact");
        System.out.println("0. Back");

        int ch = InputHelper.readInt("Choose: ");
        switch (ch) {
            case 1:
                String name = InputHelper.readString("Full Name: ");
                String phone = InputHelper.readString("Phone Number: ");
                String email = InputHelper.readString("Email: ");
                String license = InputHelper.readString("Driving License No: ");
                String address = InputHelper.readString("Address: ");
                Customer c = new Customer(0, name, phone, email, license, address);
                int cid = customerDAO.addCustomer(c);
                System.out.println("Customer registered! Customer ID: " + cid);
                FileReceiptHelper.logActivity("Registered customer #" + cid + " (" + name + ")");
                break;
            case 2:
                printCustomers(customerDAO.getAllCustomers());
                break;
            case 3:
                String kw = InputHelper.readString("Enter search keyword: ");
                printCustomers(customerDAO.searchCustomers(kw));
                break;
            case 4:
                int id = InputHelper.readInt("Customer ID to update: ");
                String newPhone = InputHelper.readString("New Phone: ");
                String newEmail = InputHelper.readString("New Email: ");
                String newAddr = InputHelper.readString("New Address: ");
                if (customerDAO.updateCustomerContact(id, newPhone, newEmail, newAddr)) {
                    System.out.println("Customer updated.");
                } else {
                    System.out.println("Customer ID not found.");
                }
                break;
            default:
                break;
        }
    }

    private static void printCustomers(List<Customer> customers) {
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        System.out.println("\n--- Customers (" + customers.size() + ") ---");
        for (Customer c : customers) {
            System.out.println(c);
        }
    }

    // ==================== 3. RENTAL MANAGEMENT ====================
    private static void rentalManagementMenu()
            throws SQLException, ResourceNotFoundException, VehicleNotAvailableException, InvalidBookingException, IOException {
        System.out.println("\n--- Rental Management ---");
        System.out.println("1. Book Vehicle (By Number of Days from Today)");
        System.out.println("2. Book Vehicle (By Custom Start & End Dates)");
        System.out.println("3. View All Rentals");
        System.out.println("4. View Active & Overdue Rentals");
        System.out.println("5. Extend Rental Period");
        System.out.println("6. Process Vehicle Return & Generate Bill");
        System.out.println("0. Back");

        int ch = InputHelper.readInt("Choose: ");
        switch (ch) {
            case 1: {
                printVehicles(vehicleDAO.getVehiclesByStatus("AVAILABLE"));
                int vid = InputHelper.readInt("Vehicle ID to book: ");
                int cid = InputHelper.readInt("Customer ID: ");
                int days = InputHelper.readInt("Number of days: ");
                int rid = fleetService.bookVehicle(vid, cid, days);
                System.out.println("Booking confirmed! Rental ID: #" + rid);
                break;
            }
            case 2: {
                printVehicles(vehicleDAO.getVehiclesByStatus("AVAILABLE"));
                int vid = InputHelper.readInt("Vehicle ID to book: ");
                int cid = InputHelper.readInt("Customer ID: ");
                LocalDate start = InputHelper.readDate("Start Date");
                LocalDate end = InputHelper.readDate("End Date");
                int rid = fleetService.bookVehicle(vid, cid, start, end);
                System.out.println("Booking confirmed! Rental ID: #" + rid);
                break;
            }
            case 3:
                printRentals(rentalDAO.getAllRentals());
                break;
            case 4:
                printRentals(rentalDAO.getActiveOrOverdueRentals());
                break;
            case 5: {
                int rid = InputHelper.readInt("Rental ID to extend: ");
                int extra = InputHelper.readInt("Extra days to add: ");
                fleetService.extendRental(rid, extra);
                System.out.println("Rental extended successfully.");
                break;
            }
            case 6: {
                printRentals(rentalDAO.getActiveOrOverdueRentals());
                int rid = InputHelper.readInt("Rental ID to return: ");
                double disc = InputHelper.readDouble("Discount % (0 if none): ");
                String payMethod = InputHelper.readString("Payment Method (CASH / CARD / UPI / PENDING): ");
                Bill bill = fleetService.returnVehicleAndGenerateBill(rid, disc, payMethod);
                System.out.println("\nVehicle returned! Generated Bill:");
                System.out.println(bill);
                System.out.println("Receipt saved to: output/receipts/bill_" + bill.getBillId() + ".txt");
                break;
            }
            default:
                break;
        }
    }

    private static void printRentals(List<Rental> rentals) {
        if (rentals.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }
        System.out.println("\n--- Rentals (" + rentals.size() + ") ---");
        for (Rental r : rentals) {
            System.out.println(r);
        }
    }

    // ==================== 4. FLEET MANAGEMENT ====================
    private static void fleetManagementMenu() throws SQLException {
        System.out.println("\n--- Fleet Management ---");
        System.out.println("1. View Available Vehicles");
        System.out.println("2. View Currently Rented Vehicles");
        System.out.println("3. View Vehicles in Maintenance");
        System.out.println("4. Send Vehicle to Maintenance");
        System.out.println("5. Mark Vehicle Back as Available");
        System.out.println("0. Back");

        int ch = InputHelper.readInt("Choose: ");
        switch (ch) {
            case 1:
                printVehicles(vehicleDAO.getVehiclesByStatus("AVAILABLE"));
                break;
            case 2:
                printVehicles(vehicleDAO.getVehiclesByStatus("RENTED"));
                break;
            case 3:
                printVehicles(vehicleDAO.getVehiclesByStatus("MAINTENANCE"));
                break;
            case 4: {
                int vid = InputHelper.readInt("Vehicle ID to move to MAINTENANCE: ");
                if (vehicleDAO.updateVehicleStatus(vid, "MAINTENANCE")) {
                    System.out.println("Vehicle marked as MAINTENANCE.");
                    FileReceiptHelper.logActivity("Vehicle #" + vid + " moved to MAINTENANCE.");
                } else {
                    System.out.println("Vehicle ID not found.");
                }
                break;
            }
            case 5: {
                int vid = InputHelper.readInt("Vehicle ID to mark AVAILABLE: ");
                if (vehicleDAO.updateVehicleStatus(vid, "AVAILABLE")) {
                    System.out.println("Vehicle is now AVAILABLE.");
                    FileReceiptHelper.logActivity("Vehicle #" + vid + " marked AVAILABLE.");
                } else {
                    System.out.println("Vehicle ID not found.");
                }
                break;
            }
            default:
                break;
        }
    }

    // ==================== 5. BILLING & PAYMENTS ====================
    private static void billingAndPaymentMenu() throws SQLException, IOException {
        System.out.println("\n--- Billing & Payments ---");
        System.out.println("1. View All Bills");
        System.out.println("2. Pay an Unpaid Bill");
        System.out.println("3. View Exported Receipt (.txt file)");
        System.out.println("4. Quick Price Estimator (Polymorphism Demo)");
        System.out.println("0. Back");

        int ch = InputHelper.readInt("Choose: ");
        switch (ch) {
            case 1: {
                List<Bill> bills = billingDAO.getAllBills();
                if (bills.isEmpty()) {
                    System.out.println("No bills generated yet.");
                } else {
                    for (Bill b : bills) {
                        System.out.println(b);
                    }
                }
                break;
            }
            case 2: {
                int bid = InputHelper.readInt("Enter Bill ID to mark PAID: ");
                String method = InputHelper.readString("Payment Method (CASH / CARD / UPI): ");
                if (billingDAO.markBillPaid(bid, method)) {
                    System.out.println("Payment recorded! Bill #" + bid + " is now PAID.");
                    FileReceiptHelper.logActivity("Paid Bill #" + bid + " via " + method.toUpperCase());
                } else {
                    System.out.println("Bill ID not found.");
                }
                break;
            }
            case 3: {
                int bid = InputHelper.readInt("Enter Bill ID to display receipt file: ");
                FileReceiptHelper.printReceiptFromFile(bid);
                break;
            }
            case 4: {
                int vid = InputHelper.readInt("Enter Vehicle ID: ");
                int days = InputHelper.readInt("Estimated rental days: ");
                Vehicle v = vehicleDAO.getVehicleById(vid);
                if (v == null) {
                    System.out.println("Vehicle not found.");
                } else {
                    double est = v.calculateRentalCharge(days);
                    System.out.println("Category: " + v.getCategoryDescription());
                    System.out.printf("Estimated Base Charge for %d days (before tax): Rs. %.2f%n", days, est);
                }
                break;
            }
            default:
                break;
        }
    }

    // ==================== 6. ADMIN DASHBOARD ====================
    private static void showAdminDashboard() throws SQLException {
        Map<String, Object> stats = billingDAO.getDashboardMetrics();
        Map<String, Integer> byType = billingDAO.getVehicleCountByType();

        System.out.println("\n================ ADMIN DASHBOARD ================");
        System.out.println("Fleet Overview:");
        System.out.println("  Total Vehicles       : " + stats.get("totalVehicles"));
        System.out.println("  - Available          : " + stats.get("availableVehicles"));
        System.out.println("  - Rented             : " + stats.get("rentedVehicles"));
        System.out.println("  - In Maintenance     : " + stats.get("maintenanceVehicles"));
        System.out.println("  Fleet by Type        : " + byType);
        System.out.println("\nCustomers & Bookings:");
        System.out.println("  Registered Customers : " + stats.get("totalCustomers"));
        System.out.println("  Active Rentals       : " + stats.get("activeRentals"));
        System.out.println("  Overdue Rentals      : " + stats.get("overdueRentals"));
        System.out.println("  Completed Rentals    : " + stats.get("completedRentals"));
        System.out.println("\nFinancial Summary:");
        System.out.printf("  Collected Revenue    : Rs. %.2f%n", (Double) stats.get("totalRevenue"));
        System.out.printf("  Pending Dues         : Rs. %.2f%n", (Double) stats.get("pendingDues"));
        System.out.println("=================================================");
    }
}
