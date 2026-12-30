package incidents;

public class InfrastructureIncident extends Incident {
    private int affectedUsers;
    private boolean criticalService;

    public InfrastructureIncident(String id,String description,double distanceFromBase, int severity,int affectedUsers, boolean criticalService) {
        super(id,description,distanceFromBase, severity);
        this.affectedUsers=affectedUsers;
        this.criticalService=criticalService;
    }
    public int getAffectedUsers() {
        return affectedUsers; }
    public boolean isCriticalService() {
        return criticalService; }
    @Override
    public String getRequiredCapability() {
        return "REPAIR";
    }

    @Override
    public double getPriorityWeight() {
        double weight =5*getSeverity();
        if (criticalService) {
            weight+=10;
        }
        double usersComponent=affectedUsers / 100.0;
        if (usersComponent>10) {
            usersComponent=10;   // this component alone must not exceed 10
        }
        weight+=usersComponent;
        return weight;
    }

    @Override
    public double getWorkload(){
        return Math.ceil(getSeverity()+affectedUsers / 500.0);
    }
}