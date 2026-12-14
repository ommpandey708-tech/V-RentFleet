public class Hatchback extends Vehicle {
    public Hatchback(int id, String regNo, String brand, String model, double dailyRate, String status) {
        super(id, regNo, brand, model, "HATCHBACK", dailyRate, status);
    }

    @Override
    public double calculateRent(int days) {
        return (days >= 3) ? (getDailyRate() * days) * 0.95 : (getDailyRate() * days);
    }
}
