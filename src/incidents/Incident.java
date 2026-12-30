package incidents;
import exceptions.InvalidOperationException;
public class Incident {
    private String id;
    private String description;
    private double distanceFromBase;
    private int severity;
    private String status;
    private String assignedUnitId;

    public Incident(String id, String description, double distanceFromBase, int severity) {
        if (severity < 1 || severity > 5) {
            throw new InvalidOperationException("Severity must be between 1 and 5");
        }

        this.id=id;
        this.description=description;
        this.distanceFromBase=distanceFromBase;
        this.severity=severity;

        this.status="OPEN";
        this.assignedUnitId=null;
    }

    public String getRequiredCapability() {
        return "GENERAL";
    }
    public double getPriorityWeight() {
        return severity * 5;
    }
    public double getWorkload(){
        return severity;
    }
    //INCIDENT INFO
    public String getId() {
        return id;
    }
    public String getDescription() {
        return description;
    }
    public double getDistanceFromBase() {
        return distanceFromBase;
    }
    public int getSeverity() {
        return severity;
    }
    public String getStatus() {
        return status;
    }
    public String getAssignedUnitId() {
        return assignedUnitId;
    }
    //ASSIGNING A UNIT

    public void assignUnit(String unitId) {
        if (status.equals("RESOLVED")){
            throw new InvalidOperationException("Cannot assign a resolved incident: " + id);
        }
        this.assignedUnitId=unitId;
        this.status="ASSIGNED";
    }

    //RESOLVING
    public void resolve() {
        if (!status.equals("ASSIGNED")) {
            throw new InvalidOperationException("Cannot resolve an incident that is not ASSIGNED: " + id);
        }
        this.status="RESOLVED";
    }
    public void restoreStatus(String status, String assignedUnitId) {
        this.status = status;
        this.assignedUnitId = assignedUnitId;
    }
    //DISPLAY INCIDENT INFO
    public void displayInfo() {
        System.out.println("Incident ID: " + id);
        System.out.println("Description: " + description);
        System.out.println("Distance From Base: " + distanceFromBase + " km");
        System.out.println("Severity: " + severity);
        System.out.println("Required Capability: " + getRequiredCapability());   // polymorphic
        System.out.println("Priority Weight: " + getPriorityWeight());           // polymorphic
        System.out.println("Workload: " + getWorkload());                       // polymorphic
        System.out.println("Status: " + status);
        System.out.println("Assigned Unit: " + (assignedUnitId==null ? "None" : assignedUnitId));
    }

}