package capabilities;

public interface FuelPowered {
    void refuel(double amount);
    double getFuelLevel();
    double getFuelCapacity();
    double consumeFuel(double amount);
    boolean hasFuelFor(double amount);
}
