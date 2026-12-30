package units;

import capabilities.BatteryPowered;
import dispatch.DispatchPolicy;
import incidents.Incident;
import exceptions.InvalidOperationException;
import exceptions.InsufficientResourceException;
public class SearchDrone extends ResponseUnit implements BatteryPowered {

    private static final double BATTERY_CAPACITY=100;
    private static final double TRAVEL_CONSUMPTION=0.6;

    private double batteryLevel;

    public SearchDrone(String id, String name, double maxSpeed) {
        super(id, name, maxSpeed);
        this.batteryLevel=BATTERY_CAPACITY;
    }
    public void restoreBatteryLevel(double level) {
        this.batteryLevel = level; }
    @Override
    public String getCapability() { return "SEARCH"; }

    @Override
    public double estimateArrivalTime(double distance) {
        return super.estimateArrivalTime(distance) * 0.85;
    }

    // BatteryPowered
    @Override
    public void recharge(double amount) {
        if (amount<=0) {
            throw new InvalidOperationException("Recharge amount must be positive");
        }
        batteryLevel=Math.min(BATTERY_CAPACITY, batteryLevel + amount);
    }

    @Override
    public double getBatteryLevel() {
        return batteryLevel;
    }

    @Override
    public double getBatteryCapacity() {
        return BATTERY_CAPACITY;
    }

    @Override
    public double consumeBattery(double amount) {
        if (amount>batteryLevel) {
            throw new InsufficientResourceException("Insufficient battery");
        }
        batteryLevel-=amount;
        return amount;
    }

    @Override
    public boolean hasBatteryFor(double amount) {
        return amount<=batteryLevel;
    }

    // Movement
    @Override
    public void move(double distance) {
        consumeBattery(distance * TRAVEL_CONSUMPTION);
        super.move(distance); // no custom message specified for drones, unlike GroundResponseUnit
    }

    // Resource Check
    @Override
    public boolean hasResourcesFor(Incident incident) {
        double outbound=incident.getDistanceFromBase() * TRAVEL_CONSUMPTION;
        double returnTrip=incident.getDistanceFromBase() * TRAVEL_CONSUMPTION;
        double searchWork=incident.getWorkload();
        return hasBatteryFor(outbound + searchWork + returnTrip);
    }

    // Dispatch Score
    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score=super.calculateDispatchScore(incident, policy);
        if (batteryLevel < policy.getLowBatteryThreshold() * BATTERY_CAPACITY) {
            score+=policy.getLowBatteryPenalty();
        }
        return score;
    }
}