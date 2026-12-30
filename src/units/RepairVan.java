package units;

import capabilities.FuelPowered;
import capabilities.SupplyCarrier;
import dispatch.DispatchPolicy;
import incidents.Incident;
import exceptions.InvalidOperationException;
import exceptions.InsufficientResourceException;
public class RepairVan extends GroundResponseUnit implements FuelPowered, SupplyCarrier {

    private static final double FUEL_CAPACITY=100;
    private static final double FUEL_EFFICIENCY=10;
    private static final int SUPPLY_CAPACITY=30;

    private double fuelLevel;
    private int supplyLevel;

    public RepairVan(String id, String name, double maxSpeed, double trafficFactor) {
        super(id, name, maxSpeed, trafficFactor);
        this.fuelLevel=FUEL_CAPACITY;
        this.supplyLevel=SUPPLY_CAPACITY;
    }
    public void restoreFuelLevel(double level) {
        this.fuelLevel = level; }
    public void restoreSupplyLevel(int level) {
        this.supplyLevel = level; }

    @Override
    public String getCapability() { return "REPAIR"; }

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

    // SupplyCarrier
    @Override
    public void loadSupplies(int number) {
        if (number<=0) {
            throw new  InvalidOperationException("Load amount must be positive");
        }
        supplyLevel=Math.min(SUPPLY_CAPACITY, supplyLevel + number);
    }

    @Override
    public void useSupplies(int number) {
        if (number<0) {
            throw new  InvalidOperationException("Cannot use a negative amount of supplies");
        }
        if (number>supplyLevel) {
            throw new InsufficientResourceException("Insufficient supplies");
        }
        supplyLevel-=number;
    }

    @Override
    public int getSupplyLevel() {
        return supplyLevel;
    }

    @Override
    public int getSupplyCapacity() {
        return SUPPLY_CAPACITY;
    }

    // Movement
    @Override
    public void move(double distance) {
        consumeFuel(distance);
        super.move(distance);
    }

    // Resource Check
    @Override
    public boolean hasResourcesFor(Incident incident) {
        boolean fuelOk=hasFuelFor(2 * incident.getDistanceFromBase());
        boolean suppliesOk=supplyLevel >= incident.getWorkload(); // InfrastructureIncident.getWorkload() == supply units needed
        return fuelOk && suppliesOk;
    }

    // Dispatch Score
    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score=super.calculateDispatchScore(incident, policy);
        if (fuelLevel<policy.getLowFuelThreshold() * FUEL_CAPACITY) {
            score+=policy.getLowFuelPenalty();
        }
        if (supplyLevel<policy.getLowSupplyThreshold() * SUPPLY_CAPACITY) {
            score+=policy.getLowSupplyPenalty();
        }
        return score;
    }
}