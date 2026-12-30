package units;
import incidents.Incident;
import dispatch.DispatchPolicy;
import exceptions.InvalidOperationException;
public class ResponseUnit {
    private String id;
    private String name;
    private double maxSpeed;
    private double totalDistanceTravelled;
    private boolean available;
    private String assignedIncidentId;
    private int completedIncidents;
    public ResponseUnit(String id,String name,double maxSpeed) {
        if(id==null||id.isEmpty()){
            throw new IllegalArgumentException("ID cannot be null or empty");
        }
        if(name==null||name.isEmpty()){
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        if (maxSpeed<=0){
            throw new IllegalArgumentException("Max speed cannot be less than 0");
        }
        this.id=id;
        this.name=name;
        this.maxSpeed=maxSpeed;
        this.totalDistanceTravelled=0;
        this.available=true;
        this.assignedIncidentId=null;
        this.completedIncidents=0;
    }
    protected void addDistance(double distance) {
        this.totalDistanceTravelled += distance;
    }
    public void move(double distance) {
        if (distance<0) {
            throw new InvalidOperationException("Distance cannot be negative");
        }
        this.totalDistanceTravelled+=distance;
        System.out.println("Unit " + id + " travelling " + distance + " km.");
    }
    public double estimateArrivalTime(double distance) {
        return distance/maxSpeed;
    }
    public String getCapability() {
        return "GENERAL";
    }
    public boolean canHandle(Incident incident){
        if (incident.getRequiredCapability().equals("GENERAL")){
            return true;
        }

        return getCapability().equals(incident.getRequiredCapability());
    }
    public boolean hasResourcesFor(Incident incident) {
        return true;
    }
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        return estimateArrivalTime(incident.getDistanceFromBase())*60 - incident.getPriorityWeight();
    }
    public boolean isAvailable() {
        return available;
    }
    public void assignToIncident(String incidentId) {
        if (!available) {
            throw new InvalidOperationException("Unit " + id + " is already assigned");
        }
        this.assignedIncidentId = incidentId;
        this.available = false;
    }
    public void releaseFromIncident() {
        this.assignedIncidentId = null;
        this.available = true;
    }
    public void incrementCompletedIncidents() {
        this.completedIncidents++;
    }
    public void displayInfo() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Capability: " + getCapability());       // polymorphic call
        System.out.println("Max Speed: " + maxSpeed + " km/h");
        System.out.println("Total Distance Travelled: " + totalDistanceTravelled + " km");
        System.out.println("Available: " + available);
        System.out.println("Assigned Incident: " + (assignedIncidentId == null ? "None" : assignedIncidentId));
        System.out.println("Completed Incidents: " + completedIncidents);
    }
    public double getMaxSpeed() {
        return maxSpeed;
    }
    public String getName() {
        return name;
    }
    public String getId() {
        return id;
    }
        // assigment page 3 incomplete first few lines
        public double getTotalDistanceTravelled() {
        return totalDistanceTravelled;
    }
        public int getCompletedIncidents() {
        return completedIncidents; }
        public String getAssignedIncidentId() {
        return assignedIncidentId;
    }
    public void restoreState(double totalDistanceTravelled, boolean available, String assignedIncidentId, int completedIncidents) {
        this.totalDistanceTravelled=totalDistanceTravelled;
        this.available=available;
        this.assignedIncidentId=assignedIncidentId;
        this.completedIncidents=completedIncidents;
    }
}
