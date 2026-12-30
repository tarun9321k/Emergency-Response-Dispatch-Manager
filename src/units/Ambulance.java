package units;

import capabilities.FuelPowered;
import capabilities.PatientCarrier;
import dispatch.DispatchPolicy;
import incidents.Incident;
import exceptions.InvalidOperationException;
import exceptions.InsufficientResourceException;
public class Ambulance extends GroundResponseUnit implements FuelPowered, PatientCarrier {

    private static final double FUEL_CAPACITY=80;
    private static final double FUEL_EFFICIENCY=12; // km per litre
    private static final int PATIENT_CAPACITY=4;

    private double fuelLevel;
    private int currentPatients;

    public Ambulance(String id, String name, double maxSpeed, double trafficFactor) {
        super(id, name, maxSpeed, trafficFactor);
        this.fuelLevel=FUEL_CAPACITY;
        this.currentPatients=0;
    }
    public void restoreFuelLevel(double level) {
        this.fuelLevel = level; }
    public void restorePatients(int count) { this.currentPatients = count;
    }
    @Override
    public String getCapability() {
        return "MEDICAL";
    }

    // FuelPowered
    @Override
    public void refuel(double amount) {
        if (amount<=0) {
            throw new InvalidOperationException("Refuel amount must be positive");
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
        return (distance/FUEL_EFFICIENCY) <= fuelLevel;
    }

    // PatientCarrier
    @Override
    public void boardPatients(int number) {
        if (number<0) {
            throw new InvalidOperationException("Cannot board a negative number of patients");
        }
        if (currentPatients + number >PATIENT_CAPACITY) {
            throw new InsufficientResourceException("Exceeds patient capacity");
        }
        currentPatients+=number;
    }

    @Override
    public void releasePatients(int number) {
        if (number<0) {
            throw new InvalidOperationException("Cannot release a negative number of patients");
        }
        if (number>currentPatients) {
            throw new InsufficientResourceException("Cannot release more patients than currently present");
        }
        currentPatients-=number;
    }

    @Override
    public int getPatientCapacity() {
        return PATIENT_CAPACITY;
    }

    @Override
    public int getCurrentPatients() {
        return currentPatients;
    }

    //Movement

    @Override
    public void move(double distance) {
        consumeFuel(distance);
        super.move(distance);
    }

    // Resource Check
    @Override
    public boolean hasResourcesFor(Incident incident) {
        int patientsNeeded=(int) incident.getWorkload(); // MedicalIncident.getWorkload() == patientCount
        int availableCapacity=PATIENT_CAPACITY-currentPatients;
        boolean patientsOk=availableCapacity>=patientsNeeded;
        boolean fuelOk=hasFuelFor(2*incident.getDistanceFromBase()); // there and back
        return patientsOk && fuelOk;
    }

    //Dispatch Score
    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score=super.calculateDispatchScore(incident, policy) + 3 * currentPatients;
        if (fuelLevel<policy.getLowFuelThreshold() * FUEL_CAPACITY) {
            score+=policy.getLowFuelPenalty();
        }
        return score;
    }
}