public class Sedan extends Vehicle {
    public Sedan(int id, String regNo, String brand, String model, double dailyRate, String status) {
        super(id, regNo, brand, model, "SEDAN", dailyRate, status);
    }

    @Override
    public double calculateRent(int days) {
        return (getDailyRate() * days) + 200;
    }
}
