import java.sql.Connection;
import java.time.LocalDate;
import java.util.Scanner;

// Frontend: Menu-driven CLI
public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection c = FleetService.getConnection()) {
            System.out.println("=== V-RENTFLEET (Connected to MySQL) ===");
        } catch (Exception e) {
            System.out.println("DB Error: " + e.getMessage());
            return;
        }

        OverdueMonitor monitor = new OverdueMonitor();
        monitor.start();

        while (true) {
            System.out.println("\n1.Vehicles  2.Customers  3.Rentals  4.Fleet Status  5.Billing  6.Dashboard  0.Exit");
            int ch = readInt("Option: ");
            if (ch == 0) break;

            try {
                switch (ch) {
                    case 1:
                        System.out.println("1.Add  2.View All  3.Search Type  4.Search MaxRate  5.Delete");
                        int v = readInt("Choice: ");
                        if (v == 1) FleetService.addVehicle(read("RegNo: "), read("Brand: "), read("Model: "), read("Type(SEDAN/SUV/HATCHBACK/BIKE): "), readDouble("Rate: "));
                        else if (v == 2) FleetService.showVehicles("SELECT * FROM vehicles", null);
                        else if (v == 3) FleetService.search(read("Type: "));
                        else if (v == 4) FleetService.search(readDouble("Max Rate: "));
                        else if (v == 5) FleetService.deleteVehicle(readInt("Vehicle ID: "));
                        break;
                    case 2:
                        System.out.println("1.Register  2.View All");
                        if (readInt("Choice: ") == 1) FleetService.addCustomer(read("Name: "), read("Phone: "), read("Email: "), read("License: "), read("Address: "));
                        else FleetService.showCustomers();
                        break;
                    case 3:
                        System.out.println("1.Book(Days)  2.Book(Dates)  3.View Rentals  4.Return & Bill");
                        int r = readInt("Choice: ");
                        if (r == 1) FleetService.bookVehicle(readInt("Vehicle ID: "), readInt("Customer ID: "), readInt("Days: "));
                        else if (r == 2) FleetService.bookVehicle(readInt("Vehicle ID: "), readInt("Customer ID: "), LocalDate.parse(read("Start(YYYY-MM-DD): ")), LocalDate.parse(read("End(YYYY-MM-DD): ")));
                        else if (r == 3) FleetService.showRentals();
                        else if (r == 4) FleetService.returnAndBill(readInt("Rental ID: "), read("Pay(CASH/CARD/UPI/PENDING): "));
                        break;
                    case 4:
                        System.out.println("1.Available  2.Rented  3.Maintenance  4.Set Status");
                        int f = readInt("Choice: ");
                        if (f == 1) FleetService.showVehicles("SELECT * FROM vehicles WHERE status=?", "AVAILABLE");
                        else if (f == 2) FleetService.showVehicles("SELECT * FROM vehicles WHERE status=?", "RENTED");
                        else if (f == 3) FleetService.showVehicles("SELECT * FROM vehicles WHERE status=?", "MAINTENANCE");
                        else if (f == 4) FleetService.updateStatus(readInt("Vehicle ID: "), read("Status(AVAILABLE/MAINTENANCE): "));
                        break;
                    case 5:
                        System.out.println("1.View Bills  2.Pay Bill");
                        if (readInt("Choice: ") == 1) FleetService.showBills();
                        else FleetService.payBill(readInt("Bill ID: "), read("Method(CASH/CARD/UPI): "));
                        break;
                    case 6:
                        FleetService.showDashboard();
                        break;
                }
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }
        monitor.interrupt();
        System.out.println("Goodbye!");
    }

    private static String read(String p) { System.out.print(p); return sc.nextLine().trim(); }
    private static int readInt(String p) { return Integer.parseInt(read(p)); }
    private static double readDouble(String p) { return Double.parseDouble(read(p)); }
}
