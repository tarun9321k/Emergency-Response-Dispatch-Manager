package units;

import capabilities.FuelPowered;
import capabilities.WaterCarrier;
import dispatch.DispatchPolicy;
import incidents.Incident;
import exceptions.InvalidOperationException;
import exceptions.InsufficientResourceException;
public class FireEngine extends GroundResponseUnit implements FuelPowered, WaterCarrier {

    private static final double FUEL_CAPACITY=150;
    private static final double FUEL_EFFICIENCY=5;
    private static final double WATER_CAPACITY=3000;

    private double fuelLevel;
    private double waterLevel;

    public FireEngine(String id, String name, double maxSpeed, double trafficFactor) {
        super(id, name, maxSpeed, trafficFactor);
        this.fuelLevel=FUEL_CAPACITY;
        this.waterLevel=WATER_CAPACITY;
    }
    public void restoreFuelLevel(double level) {
        this.fuelLevel = level; }
    public void restoreWaterLevel(double level) {
        this.waterLevel = level; }
    @Override
    public String getCapability() {
        return "FIRE";
    }

    // FuelPowered
    @Override
    public void refuel(double amount) {
        if (amount<=0) {
            throw new  InvalidOperationException("Refuel amount must be positive");
        }
        fuelLevel=Math.min(FUEL_CAPACITY, fuelLevel + amount);
    }

    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double getFuelCapacity() {
        return FUEL_CAPACITY;
    }

    @Override
    public double consumeFuel(double distance) {
        double required=distance/FUEL_EFFICIENCY;
        if (required>fuelLevel) {
            throw new InsufficientResourceException("Insufficient fuel for " + distance + " km");
        }
        fuelLevel-=required;
        return required;
    }

    @Override
    public boolean hasFuelFor(double distance) {
        return (distance/FUEL_EFFICIENCY)<=fuelLevel;
    }

    // WaterCarrier
    @Override
    public void refillWater(double amount) {
        if (amount<=0) {
            throw new  InvalidOperationException("Refill amount must be positive");
        }
        waterLevel=Math.min(WATER_CAPACITY, waterLevel + amount);
    }

    @Override
    public void useWater(double amount) {
        if (amount<0) {
            throw new  InvalidOperationException("Cannot use a negative amount of water");
        }
        if (amount>waterLevel) {
            throw new InsufficientResourceException("Insufficient water");
        }
        waterLevel-=amount;
    }

    @Override
    public double getWaterLevel() {
        return waterLevel;
    }

    @Override
    public double getWaterCapacity() {
        return WATER_CAPACITY;
    }

    //
    // Movement
    @Override
    public void move(double distance) {
        consumeFuel(distance);
        super.move(distance);
    }

    // Resource Check
    @Override
    public boolean hasResourcesFor(Incident incident) {
        boolean fuelOk = hasFuelFor(2 * incident.getDistanceFromBase());
        boolean waterOk = waterLevel >= incident.getWorkload(); // FireIncident.getWorkload() == water needed
        return fuelOk && waterOk;
    }

    //Dispatch Score
    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score=super.calculateDispatchScore(incident, policy);
        if (fuelLevel < policy.getLowFuelThreshold() * FUEL_CAPACITY) {
            score+=policy.getLowFuelPenalty();
        }
        if (waterLevel < policy.getLowWaterThreshold() * WATER_CAPACITY) {
            score+=policy.getLowWaterPenalty();
        }
        return score;
    }
}