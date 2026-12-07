package com.vrentfleet.backend.dao;

import com.vrentfleet.backend.model.Rental;
import com.vrentfleet.backend.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Rental bookings, returns, and JDBC transactions.
 */
public class RentalDAO {

    private Rental mapJoinedRow(ResultSet rs) throws SQLException {
        Rental r = new Rental();
        r.setRentalId(rs.getInt("rental_id"));
        r.setVehicleId(rs.getInt("vehicle_id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setStartDate(rs.getDate("start_date").toLocalDate());
        r.setEndDate(rs.getDate("end_date").toLocalDate());
        Date actual = rs.getDate("actual_return_date");
        r.setActualReturnDate(actual != null ? actual.toLocalDate() : null);
        r.setStatus(rs.getString("status"));
        r.setVehicleInfo(rs.getString("brand") + " " + rs.getString("model_name")
                + " [" + rs.getString("registration_no") + "]");
        r.setCustomerName(rs.getString("full_name"));
        return r;
    }

    public int createRentalTransaction(Rental rental) throws SQLException {
        String insertSql = "INSERT INTO rentals (vehicle_id, customer_id, start_date, end_date, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
        String updateVehicleSql = "UPDATE vehicles SET status = 'RENTED' WHERE vehicle_id = ? AND status = 'AVAILABLE'";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement updatePs = conn.prepareStatement(updateVehicleSql)) {
                updatePs.setInt(1, rental.getVehicleId());
                int updated = updatePs.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return -1;
                }
            }

            int generatedId = -1;
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertPs.setInt(1, rental.getVehicleId());
                insertPs.setInt(2, rental.getCustomerId());
                insertPs.setDate(3, Date.valueOf(rental.getStartDate()));
                insertPs.setDate(4, Date.valueOf(rental.getEndDate()));
                insertPs.executeUpdate();
                try (ResultSet keys = insertPs.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                    }
                }
            }

            conn.commit();
            return generatedId;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void completeReturnTransaction(int rentalId, int vehicleId, LocalDate actualReturnDate) throws SQLException {
        String updateRentalSql = "UPDATE rentals SET actual_return_date = ?, status = 'RETURNED' WHERE rental_id = ?";
        String updateVehicleSql = "UPDATE vehicles SET status = 'AVAILABLE' WHERE vehicle_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(updateRentalSql);
                 PreparedStatement ps2 = conn.prepareStatement(updateVehicleSql)) {
                ps1.setDate(1, Date.valueOf(actualReturnDate));
                ps1.setInt(2, rentalId);
                ps1.executeUpdate();

                ps2.setInt(1, vehicleId);
                ps2.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public Rental getRentalById(int rentalId) throws SQLException {
        String sql = "SELECT r.*, v.brand, v.model_name, v.registration_no, c.full_name "
                   + "FROM rentals r "
                   + "JOIN vehicles v ON r.vehicle_id = v.vehicle_id "
                   + "JOIN customers c ON r.customer_id = c.customer_id "
                   + "WHERE r.rental_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rentalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapJoinedRow(rs);
                }
            }
        }
        return null;
    }

    public List<Rental> getAllRentals() throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT r.*, v.brand, v.model_name, v.registration_no, c.full_name "
                   + "FROM rentals r "
                   + "JOIN vehicles v ON r.vehicle_id = v.vehicle_id "
                   + "JOIN customers c ON r.customer_id = c.customer_id "
                   + "ORDER BY r.rental_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapJoinedRow(rs));
            }
        }
        return list;
    }

    public List<Rental> getActiveOrOverdueRentals() throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT r.*, v.brand, v.model_name, v.registration_no, c.full_name "
                   + "FROM rentals r "
                   + "JOIN vehicles v ON r.vehicle_id = v.vehicle_id "
                   + "JOIN customers c ON r.customer_id = c.customer_id "
                   + "WHERE r.status IN ('ACTIVE', 'OVERDUE') "
                   + "ORDER BY r.end_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapJoinedRow(rs));
            }
        }
        return list;
    }

    public boolean extendRentalEndDate(int rentalId, LocalDate newEndDate) throws SQLException {
        String sql = "UPDATE rentals SET end_date = ?, status = 'ACTIVE' WHERE rental_id = ? AND status IN ('ACTIVE', 'OVERDUE')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(newEndDate));
            ps.setInt(2, rentalId);
            return ps.executeUpdate() > 0;
        }
    }

    public int markOverdueRentals() throws SQLException {
        String sql = "UPDATE rentals SET status = 'OVERDUE' WHERE status = 'ACTIVE' AND end_date < CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }

    public int countOverdueRentals() throws SQLException {
        String sql = "SELECT COUNT(*) FROM rentals WHERE status = 'OVERDUE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
