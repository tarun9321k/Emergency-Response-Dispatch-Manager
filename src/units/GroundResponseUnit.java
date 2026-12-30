package units;
import exceptions.InvalidOperationException;
public class GroundResponseUnit extends ResponseUnit {
    private double trafficFactor;

    public GroundResponseUnit(String id, String name, double maxSpeed, double trafficFactor) {
        super(id, name, maxSpeed);
        if (trafficFactor < 1.0) {
            throw new IllegalArgumentException("Traffic factor cannot be less than 1.0");
        }
        this.trafficFactor = trafficFactor;
    }
    public double getTrafficFactor() {
        return trafficFactor;
    }

    @Override
    public double estimateArrivalTime(double distance) {
        return (distance / getMaxSpeed()) * trafficFactor;

    }

    @Override
    public void move(double distance) {
        if (distance<0) {
            throw new InvalidOperationException("Distance cannot be negative");
        }
        addDistance(distance);
        System.out.println("Unit " + getId() + " driving " + distance + " km by road (traffic factor " + trafficFactor + ").");
    }
}