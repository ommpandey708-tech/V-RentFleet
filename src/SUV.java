public class SUV extends Vehicle {
    public SUV(int id, String regNo, String brand, String model, double dailyRate, String status) {
        super(id, regNo, brand, model, "SUV", dailyRate, status);
    }

    @Override
    public double calculateRent(int days) {
        return (getDailyRate() * days) * 1.10;
    }
}
