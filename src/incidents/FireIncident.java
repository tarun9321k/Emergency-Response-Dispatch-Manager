package incidents;

public class FireIncident extends Incident {
    private double affectedArea;
    private boolean hazardousMaterial;
    public FireIncident(String id,String description,double distanceFromBase,int severity,double affectedArea,boolean hazardousMaterial) {
        super(id, description, distanceFromBase, severity);
        this.affectedArea = affectedArea;
        this.hazardousMaterial = hazardousMaterial;
    }
    public double getAffectedArea() {
        return affectedArea;
    }
    public boolean isHazardousMaterial() {
        return hazardousMaterial;
    }
    @Override
    public String getRequiredCapability() {
        return "FIRE";
    }
    @Override
    public double getPriorityWeight() {
        double weight=7*getSeverity();
        if (hazardousMaterial) {
            weight+=15;
        }
        return weight;
    }
    @Override
    public double getWorkload() {
        return 300*getSeverity()+0.2 * affectedArea;
    }
}
