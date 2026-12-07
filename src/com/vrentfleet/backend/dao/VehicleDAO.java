package com.vrentfleet.backend.dao;

import com.vrentfleet.backend.model.Bike;
import com.vrentfleet.backend.model.Hatchback;
import com.vrentfleet.backend.model.SUV;
import com.vrentfleet.backend.model.Sedan;
import com.vrentfleet.backend.model.Vehicle;
import com.vrentfleet.backend.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Vehicle CRUD, Fleet status, and overloaded searches.
 */
public class VehicleDAO {

    private Vehicle mapRowToVehicle(ResultSet rs) throws SQLException {
        int id = rs.getInt("vehicle_id");
        String regNo = rs.getString("registration_no");
        String brand = rs.getString("brand");
        String model = rs.getString("model_name");
        String type = rs.getString("vehicle_type").toUpperCase();
        double rate = rs.getDouble("daily_rate");
        String fuel = rs.getString("fuel_type");
        int seats = rs.getInt("seating_capacity");
        String status = rs.getString("status");

        switch (type) {
            case "SEDAN":
                return new Sedan(id, regNo, brand, model, rate, fuel, seats, status);
            case "SUV":
                return new SUV(id, regNo, brand, model, rate, fuel, seats, status);
            case "HATCHBACK":
                return new Hatchback(id, regNo, brand, model, rate, fuel, seats, status);
            case "BIKE":
                return new Bike(id, regNo, brand, model, rate, fuel, seats, status);
            default:
                return new Sedan(id, regNo, brand, model, rate, fuel, seats, status);
        }
    }

    public int addVehicle(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles (registration_no, brand, model_name, vehicle_type, daily_rate, fuel_type, seating_capacity, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, vehicle.getRegistrationNo());
            ps.setString(2, vehicle.getBrand());
            ps.setString(3, vehicle.getModelName());
            ps.setString(4, vehicle.getVehicleType());
            ps.setDouble(5, vehicle.getDailyRate());
            ps.setString(6, vehicle.getFuelType());
            ps.setInt(7, vehicle.getSeatingCapacity());
            ps.setString(8, vehicle.getStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public Vehicle getVehicleById(int vehicleId) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToVehicle(rs);
                }
            }
        }
        return null;
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY vehicle_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToVehicle(rs));
            }
        }
        return list;
    }

    public List<Vehicle> getVehiclesByStatus(String status) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE status = ? ORDER BY vehicle_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToVehicle(rs));
                }
            }
        }
        return list;
    }

    // Method Overloading #1: Search vehicles by type (SEDAN, SUV, HATCHBACK, BIKE)
    public List<Vehicle> searchVehicles(String vehicleType) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE vehicle_type = ? ORDER BY daily_rate";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleType.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToVehicle(rs));
                }
            }
        }
        return list;
    }

    // Method Overloading #2: Search vehicles within a maximum daily rate
    public List<Vehicle> searchVehicles(double maxDailyRate) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE daily_rate <= ? ORDER BY daily_rate";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, maxDailyRate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToVehicle(rs));
                }
            }
        }
        return list;
    }

    public boolean updateVehicleDetails(int vehicleId, double newDailyRate, String newStatus) throws SQLException {
        String sql = "UPDATE vehicles SET daily_rate = ?, status = ? WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newDailyRate);
            ps.setString(2, newStatus.toUpperCase());
            ps.setInt(3, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateVehicleStatus(int vehicleId, String status) throws SQLException {
        String sql = "UPDATE vehicles SET status = ? WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            ps.setInt(2, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteVehicle(int vehicleId) throws SQLException {
        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }
}
