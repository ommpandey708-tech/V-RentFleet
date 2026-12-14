// OOP (Class Blueprint) + ABSTRACTION (abstract class) + INHERITANCE (Parent/Superclass for Sedan, SUV, Hatchback, Bike)
public abstract class Vehicle {

    // ENCAPSULATION: Data hiding using 'private' variables (cannot be accessed directly outside this class)
    private int id;
    private String regNo, brand, model, type, status;
    private double dailyRate;

    // CONSTRUCTOR: Initializes Vehicle object properties (called via super(...) from child classes)
    public Vehicle(int id, String regNo, String brand, String model, String type, double dailyRate, String status) {
        this.id = id;
        this.regNo = regNo;
        this.brand = brand;
        this.model = model;
        this.type = type;
        this.dailyRate = dailyRate;
        this.status = status;
    }

    // ABSTRACTION & RUNTIME POLYMORPHISM: Abstract method without body; child classes MUST override it
    public abstract double calculateRent(int days);

    // ENCAPSULATION: Public Getters & Setters provide controlled access to private fields
    public int getId() { return id; }
    public String getType() { return type; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getRegNo() { return regNo; }
    public double getDailyRate() { return dailyRate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // STATIC FACTORY METHOD & POLYMORPHISM: Returns a Vehicle reference pointing to a specific subclass object
    public static Vehicle create(int id, String reg, String brand, String model, String type, double rate, String status) {
        switch (type.toUpperCase()) {
            case "SUV":       return new SUV(id, reg, brand, model, rate, status);
            case "HATCHBACK": return new Hatchback(id, reg, brand, model, rate, status);
            case "BIKE":      return new Bike(id, reg, brand, model, rate, status);
            default:          return new Sedan(id, reg, brand, model, rate, status);
        }
    }

    // METHOD OVERRIDING: Overrides Object.toString() to format Vehicle details cleanly when printed
    @Override
    public String toString() {
        return String.format("[%d] %-9s | %-10s %-10s | %-10s | Rs. %.2f/day | %s",
                id, type, brand, model, regNo, dailyRate, status);
    }
}
