package com.vrentfleet.backend.util;

import com.vrentfleet.backend.model.Bill;
import com.vrentfleet.backend.model.Customer;
import com.vrentfleet.backend.model.Rental;
import com.vrentfleet.backend.model.Vehicle;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * File Handling utility using BufferedWriter/FileWriter and BufferedReader/FileReader.
 * Exports rental receipts as .txt files to output/receipts/ and writes logs to output/logs/.
 */
public class FileReceiptHelper {
    private static final String RECEIPTS_DIR = "output" + File.separator + "receipts";
    private static final String LOGS_DIR = "output" + File.separator + "logs";
    private static final String LOG_FILE = LOGS_DIR + File.separator + "activity.log";
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String exportReceipt(Bill bill, Rental rental, Vehicle vehicle, Customer customer)
            throws IOException {
        File dir = new File(RECEIPTS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String filePath = RECEIPTS_DIR + File.separator + "bill_" + bill.getBillId() + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("====================================================\n");
            writer.write("         V-RENTFLEET VEHICLE RENTAL RECEIPT         \n");
            writer.write("====================================================\n");
            writer.write(String.format("Bill ID        : #%d%n", bill.getBillId()));
            writer.write(String.format("Rental ID      : #%d%n", rental.getRentalId()));
            writer.write(String.format("Generated On   : %s%n", LocalDateTime.now().format(TS_FORMAT)));
            writer.write("----------------------------------------------------\n");
            writer.write(String.format("Customer       : %s (ID: %d)%n", customer.getFullName(), customer.getCustomerId()));
            writer.write(String.format("Phone / License: %s | %s%n", customer.getPhone(), customer.getLicenseNo()));
            writer.write(String.format("Vehicle        : %s %s (%s)%n", vehicle.getBrand(), vehicle.getModelName(), vehicle.getVehicleType()));
            writer.write(String.format("Registration   : %s%n", vehicle.getRegistrationNo()));
            writer.write(String.format("Rental Period  : %s to %s (%d days)%n",
                    rental.getStartDate(), rental.getEndDate(), bill.getRentalDays()));
            writer.write("----------------------------------------------------\n");
            writer.write(String.format("Base Charge    : Rs. %10.2f%n", bill.getBaseAmount()));
            writer.write(String.format("Late Fee       : Rs. %10.2f%n", bill.getLateFee()));
            writer.write(String.format("Discount       : Rs. %10.2f%n", bill.getDiscountAmount()));
            writer.write(String.format("GST (5%%)       : Rs. %10.2f%n", bill.getTaxAmount()));
            writer.write("----------------------------------------------------\n");
            writer.write(String.format("TOTAL AMOUNT   : Rs. %10.2f%n", bill.getTotalAmount()));
            writer.write(String.format("Payment Status : %s (%s)%n", bill.getPaymentStatus(), bill.getPaymentMethod()));
            writer.write("====================================================\n");
            writer.write("       Thank you for riding with V-RentFleet!       \n");
            writer.write("====================================================\n");
        }

        logActivity("Exported receipt file: " + filePath);
        return filePath;
    }

    public static void printReceiptFromFile(int billId) throws IOException {
        File file = new File(RECEIPTS_DIR + File.separator + "bill_" + billId + ".txt");
        if (!file.exists()) {
            System.out.println("No exported receipt file found for Bill #" + billId);
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }

    public static synchronized void logActivity(String message) {
        File dir = new File(LOGS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            String timestamp = LocalDateTime.now().format(TS_FORMAT);
            writer.write("[" + timestamp + "] " + message);
            writer.newLine();
        } catch (IOException ignored) {
        }
    }
}
