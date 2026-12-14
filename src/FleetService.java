import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Properties;

// Backend: JDBC, Transactions, Method Overloading, Polymorphism & File Handling
public class FleetService {
    // JDBC connector
    public static Connection getConnection() throws Exception {
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            p.load(fis);
        }
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.user"),
                p.getProperty("db.password"));
    }

    // 1. Vehicle & 4. Fleet Management
    // Create
    public static void addVehicle(String reg, String brand, String model, String type, double rate) throws Exception {
        String sql = "INSERT INTO vehicles (registration_no, brand, model_name, vehicle_type, daily_rate, status) VALUES (?,?,?,?,?,'AVAILABLE')";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reg.toUpperCase());
            ps.setString(2, brand);
            ps.setString(3, model);
            ps.setString(4, type.toUpperCase());
            ps.setDouble(5, rate);
            ps.executeUpdate();
            System.out.println("Vehicle added!");
        }
    }

    // Read
    public static void showVehicles(String filterSql, String param) throws Exception {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(filterSql)) {
            if (param != null)
                ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(Vehicle.create(rs.getInt("vehicle_id"), rs.getString("registration_no"),
                            rs.getString("brand"), rs.getString("model_name"), rs.getString("vehicle_type"),
                            rs.getDouble("daily_rate"), rs.getString("status")));
                }
            }
        }
    }

    // Method Overloading: search by type vs max daily rate
    public static void search(String type) throws Exception {
        showVehicles("SELECT * FROM vehicles WHERE vehicle_type=?", type.toUpperCase());
    }

    public static void search(double maxRate) throws Exception {
        try (Connection c = getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM vehicles WHERE daily_rate <= ?")) {
            ps.setDouble(1, maxRate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(Vehicle.create(rs.getInt("vehicle_id"), rs.getString("registration_no"),
                            rs.getString("brand"), rs.getString("model_name"), rs.getString("vehicle_type"),
                            rs.getDouble("daily_rate"), rs.getString("status")));
                }
            }
        }
    }

    // Update
    public static void updateStatus(int id, String status) throws Exception {
        try (Connection c = getConnection();
                PreparedStatement ps = c.prepareStatement("UPDATE vehicles SET status=? WHERE vehicle_id=?")) {
            ps.setString(1, status.toUpperCase());
            ps.setInt(2, id);
            if (ps.executeUpdate() == 0)
                throw new FleetException("Vehicle ID not found.");
            System.out.println("Status updated to " + status.toUpperCase());
        }
    }

    // Delete
    public static void deleteVehicle(int id) throws Exception {
        try (Connection c = getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM vehicles WHERE vehicle_id=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0)
                throw new FleetException("Vehicle ID not found.");
            System.out.println("Vehicle deleted.");
        }
    }

    // 2. Customer Management
    public static void addCustomer(String name, String phone, String email, String license, String address)
            throws Exception {
        String sql = "INSERT INTO customers (full_name, phone, email, license_no, address) VALUES (?,?,?,?,?)";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, license);
            ps.setString(5, address);
            ps.executeUpdate();
            System.out.println("Customer registered!");
        }
    }

    public static void showCustomers() throws Exception {
        try (Connection c = getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM customers");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("[%d] %-16s | %s | %s%n", rs.getInt("customer_id"),
                        rs.getString("full_name"), rs.getString("phone"), rs.getString("license_no"));
            }
        }
    }

    // 3. Rental Management (Method Overloading + Synchronization + JDBC
    // Transaction)
    public static synchronized void bookVehicle(int vid, int cid, int days) throws Exception {
        if (days <= 0)
            throw new FleetException("Days must be > 0.");
        bookVehicle(vid, cid, LocalDate.now(), LocalDate.now().plusDays(days));
    }

    public static synchronized void bookVehicle(int vid, int cid, LocalDate start, LocalDate end) throws Exception {
        if (!end.isAfter(start))
            throw new FleetException("End date must be after start date.");
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement check = c.prepareStatement(
                        "UPDATE vehicles SET status='RENTED' WHERE vehicle_id=? AND status='AVAILABLE'")) {
                    check.setInt(1, vid);
                    if (check.executeUpdate() == 0)
                        throw new FleetException("Vehicle not available.");
                }
                try (PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO rentals (vehicle_id, customer_id, start_date, end_date, status) VALUES (?,?,?,?,'ACTIVE')")) {
                    ins.setInt(1, vid);
                    ins.setInt(2, cid);
                    ins.setDate(3, Date.valueOf(start));
                    ins.setDate(4, Date.valueOf(end));
                    ins.executeUpdate();
                }
                c.commit();
                System.out.println("Vehicle booked successfully!");
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    public static void showRentals() throws Exception {
        String sql = "SELECT r.rental_id, v.brand, v.model_name, c.full_name, r.start_date, r.end_date, r.status "
                + "FROM rentals r JOIN vehicles v ON r.vehicle_id=v.vehicle_id JOIN customers c ON r.customer_id=c.customer_id ORDER BY r.rental_id DESC";
        try (Connection c = getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("[Rental #%d] %s %s | %s | %s to %s | %s%n", rs.getInt("rental_id"),
                        rs.getString("brand"), rs.getString("model_name"), rs.getString("full_name"),
                        rs.getDate("start_date"), rs.getDate("end_date"), rs.getString("status"));
            }
        }
    }

    // 5. Billing & File Handling + Polymorphism
    public static void returnAndBill(int rentalId, String payMethod) throws Exception {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                int vid;
                LocalDate start, end;
                String q = "SELECT r.vehicle_id, r.start_date, r.end_date, r.status, v.registration_no, v.brand, v.model_name, v.vehicle_type, v.daily_rate "
                        + "FROM rentals r JOIN vehicles v ON r.vehicle_id=v.vehicle_id WHERE r.rental_id=?";
                Vehicle v;
                try (PreparedStatement ps = c.prepareStatement(q)) {
                    ps.setInt(1, rentalId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next())
                            throw new FleetException("Rental not found.");
                        if ("RETURNED".equals(rs.getString("status")))
                            throw new FleetException("Already returned.");
                        vid = rs.getInt("vehicle_id");
                        start = rs.getDate("start_date").toLocalDate();
                        end = rs.getDate("end_date").toLocalDate();
                        v = Vehicle.create(vid, rs.getString("registration_no"), rs.getString("brand"),
                                rs.getString("model_name"), rs.getString("vehicle_type"), rs.getDouble("daily_rate"),
                                "RENTED");
                    }
                }

                int days = (int) Math.max(1, ChronoUnit.DAYS.between(start, end));
                long lateDays = Math.max(0, ChronoUnit.DAYS.between(end, LocalDate.now()));
                double base = v.calculateRent(days); // Polymorphism!
                double lateFee = lateDays * (v.getDailyRate() * 1.5);
                double tax = (base + lateFee) * 0.05;
                double total = base + lateFee + tax;
                String method = payMethod.toUpperCase();
                String payStatus = "PENDING".equals(method) ? "UNPAID" : "PAID";

                try (PreparedStatement u1 = c.prepareStatement(
                        "UPDATE rentals SET actual_return_date=CURDATE(), status='RETURNED' WHERE rental_id=?");
                        PreparedStatement u2 = c
                                .prepareStatement("UPDATE vehicles SET status='AVAILABLE' WHERE vehicle_id=?")) {
                    u1.setInt(1, rentalId);
                    u1.executeUpdate();
                    u2.setInt(1, vid);
                    u2.executeUpdate();
                }

                int billId = 0;
                String bSql = "INSERT INTO bills (rental_id, rental_days, base_amount, late_fee, tax_amount, total_amount, payment_method, payment_status) VALUES (?,?,?,?,?,?,?,?)";
                try (PreparedStatement b = c.prepareStatement(bSql, Statement.RETURN_GENERATED_KEYS)) {
                    b.setInt(1, rentalId);
                    b.setInt(2, days);
                    b.setDouble(3, base);
                    b.setDouble(4, lateFee);
                    b.setDouble(5, tax);
                    b.setDouble(6, total);
                    b.setString(7, method);
                    b.setString(8, payStatus);
                    b.executeUpdate();
                    try (ResultSet k = b.getGeneratedKeys()) {
                        if (k.next())
                            billId = k.getInt(1);
                    }
                }
                c.commit();

                // File Handling: save .txt receipt
                String fileName = "receipt_bill_" + billId + ".txt";
                try (FileWriter fw = new FileWriter(fileName)) {
                    fw.write(String.format(
                            "V-RENTFLEET BILL #%d | Rental #%d%nVehicle: %s %s (%s)%nDays: %d | Total: Rs. %.2f (%s - %s)%n",
                            billId, rentalId, v.getBrand(), v.getModel(), v.getType(), days, total, payStatus, method));
                }
                System.out.printf("Returned! Bill #%d | Total: Rs. %.2f | Saved %s%n", billId, total, fileName);
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    public static void showBills() throws Exception {
        try (Connection c = getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM bills ORDER BY bill_id DESC");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("[Bill #%d] Rental #%d | Rs. %.2f | %s (%s)%n", rs.getInt("bill_id"),
                        rs.getInt("rental_id"), rs.getDouble("total_amount"), rs.getString("payment_status"),
                        rs.getString("payment_method"));
            }
        }
    }

    public static void payBill(int billId, String method) throws Exception {
        try (Connection c = getConnection();
                PreparedStatement ps = c
                        .prepareStatement("UPDATE bills SET payment_status='PAID', payment_method=? WHERE bill_id=?")) {
            ps.setString(1, method.toUpperCase());
            ps.setInt(2, billId);
            if (ps.executeUpdate() == 0)
                throw new FleetException("Bill not found.");
            System.out.println("Bill marked PAID.");
        }
    }

    // 6. Admin Dashboard
    public static void showDashboard() throws Exception {
        try (Connection c = getConnection()) {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("Vehicles (Total/Available/Rented): " + count(c, "SELECT COUNT(*) FROM vehicles") + " / "
                    + count(c, "SELECT COUNT(*) FROM vehicles WHERE status='AVAILABLE'") + " / "
                    + count(c, "SELECT COUNT(*) FROM vehicles WHERE status='RENTED'"));
            System.out.println("Customers: " + count(c, "SELECT COUNT(*) FROM customers")
                    + " | Active Rentals: " + count(c, "SELECT COUNT(*) FROM rentals WHERE status='ACTIVE'")
                    + " | Overdue: " + count(c, "SELECT COUNT(*) FROM rentals WHERE status='OVERDUE'"));
            try (PreparedStatement ps = c
                    .prepareStatement("SELECT COALESCE(SUM(total_amount),0) FROM bills WHERE payment_status='PAID'");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    System.out.printf("Total Revenue: Rs. %.2f%n", rs.getDouble(1));
            }
        }
    }

    private static int count(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
