package com.vrentfleet.backend.dao;

import com.vrentfleet.backend.model.Bill;
import com.vrentfleet.backend.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object for Billing, Payments, and Admin Dashboard statistics.
 */
public class BillingDAO {

    private Bill mapRow(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setBillId(rs.getInt("bill_id"));
        b.setRentalId(rs.getInt("rental_id"));
        b.setRentalDays(rs.getInt("rental_days"));
        b.setBaseAmount(rs.getDouble("base_amount"));
        b.setLateFee(rs.getDouble("late_fee"));
        b.setDiscountAmount(rs.getDouble("discount_amount"));
        b.setTaxAmount(rs.getDouble("tax_amount"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setPaymentMethod(rs.getString("payment_method"));
        b.setPaymentStatus(rs.getString("payment_status"));
        Timestamp ts = rs.getTimestamp("generated_at");
        b.setGeneratedAt(ts != null ? ts.toLocalDateTime() : null);
        return b;
    }

    public int saveBill(Bill bill) throws SQLException {
        String sql = "INSERT INTO bills (rental_id, rental_days, base_amount, late_fee, discount_amount, tax_amount, total_amount, payment_method, payment_status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bill.getRentalId());
            ps.setInt(2, bill.getRentalDays());
            ps.setDouble(3, bill.getBaseAmount());
            ps.setDouble(4, bill.getLateFee());
            ps.setDouble(5, bill.getDiscountAmount());
            ps.setDouble(6, bill.getTaxAmount());
            ps.setDouble(7, bill.getTotalAmount());
            ps.setString(8, bill.getPaymentMethod());
            ps.setString(9, bill.getPaymentStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public Bill getBillById(int billId) throws SQLException {
        String sql = "SELECT * FROM bills WHERE bill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Bill getBillByRentalId(int rentalId) throws SQLException {
        String sql = "SELECT * FROM bills WHERE rental_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rentalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Bill> getAllBills() throws SQLException {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT * FROM bills ORDER BY bill_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean markBillPaid(int billId, String paymentMethod) throws SQLException {
        String sql = "UPDATE bills SET payment_status = 'PAID', payment_method = ? WHERE bill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentMethod.toUpperCase());
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        }
    }

    public Map<String, Object> getDashboardMetrics() throws SQLException {
        Map<String, Object> stats = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection()) {
            stats.put("totalVehicles", queryInt(conn, "SELECT COUNT(*) FROM vehicles"));
            stats.put("availableVehicles", queryInt(conn, "SELECT COUNT(*) FROM vehicles WHERE status = 'AVAILABLE'"));
            stats.put("rentedVehicles", queryInt(conn, "SELECT COUNT(*) FROM vehicles WHERE status = 'RENTED'"));
            stats.put("maintenanceVehicles", queryInt(conn, "SELECT COUNT(*) FROM vehicles WHERE status = 'MAINTENANCE'"));
            stats.put("totalCustomers", queryInt(conn, "SELECT COUNT(*) FROM customers"));
            stats.put("activeRentals", queryInt(conn, "SELECT COUNT(*) FROM rentals WHERE status = 'ACTIVE'"));
            stats.put("overdueRentals", queryInt(conn, "SELECT COUNT(*) FROM rentals WHERE status = 'OVERDUE'"));
            stats.put("completedRentals", queryInt(conn, "SELECT COUNT(*) FROM rentals WHERE status = 'RETURNED'"));
            stats.put("totalRevenue", queryDouble(conn, "SELECT COALESCE(SUM(total_amount), 0) FROM bills WHERE payment_status = 'PAID'"));
            stats.put("pendingDues", queryDouble(conn, "SELECT COALESCE(SUM(total_amount), 0) FROM bills WHERE payment_status = 'UNPAID'"));
        }
        return stats;
    }

    public Map<String, Integer> getVehicleCountByType() throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        String sql = "SELECT vehicle_type, COUNT(*) AS cnt FROM vehicles GROUP BY vehicle_type ORDER BY vehicle_type";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("vehicle_type"), rs.getInt("cnt"));
            }
        }
        return counts;
    }

    private int queryInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double queryDouble(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}
