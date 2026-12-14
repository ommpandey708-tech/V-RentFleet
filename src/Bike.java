public class Bike extends Vehicle {
    public Bike(int id, String regNo, String brand, String model, double dailyRate, String status) {
        super(id, regNo, brand, model, "BIKE", dailyRate, status);
    }

    @Override
    public double calculateRent(int days) {
        return (getDailyRate() * days) + 100;
    }
}
