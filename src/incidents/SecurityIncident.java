package incidents;

public class SecurityIncident extends Incident {
    private int peopleAtRisk;
    private boolean weaponsInvolved;

    public SecurityIncident(String id, String description, double distanceFromBase, int severity, int peopleAtRisk, boolean weaponsInvolved) {
        super(id, description, distanceFromBase, severity);
        this.peopleAtRisk= peopleAtRisk;
        this.weaponsInvolved= weaponsInvolved;
    }

    @Override
    public String getRequiredCapability() {
        return "SECURITY";
    }

    @Override
    public double getPriorityWeight() {
        double weight=6 * getSeverity() + 2 * peopleAtRisk;
        if (weaponsInvolved) {
            weight+=25;
        }
        return weight;
    }

    @Override
    public double getWorkload() {
        return Math.ceil(peopleAtRisk / 2.0);
    }

    public int getPeopleAtRisk() { return peopleAtRisk; }
    public boolean isWeaponsInvolved() { return weaponsInvolved; }
}