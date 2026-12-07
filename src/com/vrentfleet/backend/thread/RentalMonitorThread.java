package com.vrentfleet.backend.thread;

import com.vrentfleet.backend.dao.RentalDAO;
import com.vrentfleet.backend.util.FileReceiptHelper;

import java.sql.SQLException;

/**
 * Background daemon thread demonstrating Multithreading in Core Java.
 * Periodically checks MySQL for active rentals past their return date and flags them OVERDUE.
 */
public class RentalMonitorThread extends Thread {
    private static final long CHECK_INTERVAL_MS = 30_000;
    private final RentalDAO rentalDAO = new RentalDAO();
    private volatile boolean running = true;
    private volatile int currentOverdueCount = 0;

    public RentalMonitorThread() {
        super("V-RentFleet-OverdueMonitor");
        setDaemon(true);
    }

    public int getCurrentOverdueCount() {
        return currentOverdueCount;
    }

    public void stopMonitor() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        while (running) {
            try {
                int newlyFlagged = rentalDAO.markOverdueRentals();
                currentOverdueCount = rentalDAO.countOverdueRentals();
                if (newlyFlagged > 0) {
                    FileReceiptHelper.logActivity(
                            "[MonitorThread] Flagged " + newlyFlagged + " rental(s) as OVERDUE.");
                }
                Thread.sleep(CHECK_INTERVAL_MS);
            } catch (InterruptedException e) {
                if (!running) {
                    break;
                }
            } catch (SQLException e) {
                FileReceiptHelper.logActivity("[MonitorThread] DB check skipped: " + e.getMessage());
                try {
                    Thread.sleep(CHECK_INTERVAL_MS);
                } catch (InterruptedException ie) {
                    break;
                }
            }
        }
    }
}
