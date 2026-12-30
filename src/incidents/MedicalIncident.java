package incidents;

public class MedicalIncident extends Incident {
    private int patientCount;
    private int criticalPatients;

    public MedicalIncident(String id,String description,double distanceFromBase,int severity,int patientCount,int criticalPatients) {
        super(id, description, distanceFromBase, severity);
        if (criticalPatients > patientCount) {
            throw new IllegalArgumentException("Critical patients cannot exceed patient count");
        }
        this.patientCount=patientCount;
        this.criticalPatients=criticalPatients;
    }
    public int getPatientCount() {
        return patientCount;
    }
    public int getCriticalPatients() {
        return criticalPatients;
    }
    @Override
    public String getRequiredCapability() {
        return "MEDICAL";
    }

    @Override
    public double getPriorityWeight() {
        return 6 * getSeverity() + 3 * criticalPatients;
    }

    @Override
    public double getWorkload() {
        return patientCount;
    }
}