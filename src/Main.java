import dispatch.DispatchManager;
import units.*;
import incidents.*;

import java.util.Scanner;

public class Main {

    private static DispatchManager manager = new DispatchManager();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addUnit(); break;
                    case "2": removeUnit(); break;
                    case "3": reportIncident(); break;
                    case "4": removeIncident(); break;
                    case "5": findUnit(); break;
                    case "6": findIncident(); break;
                    case "7": listUnits(); break;
                    case "8": listIncidents(); break;
                    case "9": previewDispatch(); break;
                    case "10": dispatchBest(); break;
                    case "11": resolveIncident(); break;
                    case "12": refuelAll(); break;
                    case "13": rechargeAll(); break;
                    case "14": refillWater(); break;
                    case "15": restockSupplies(); break;
                    case "16": System.out.println(manager.generateReport()); break;
                    case "17": manager.displayUnserviceableIncidents(); break;
                    case "18": saveState(); break;
                    case "19": loadState(); break;
                    case "20": running = false; break;
                    default: System.out.println("Invalid menu option.");
                }
            } catch (Exception e) {
                // A recoverable error must not terminate the application.
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Exiting Emergency Dispatch System.");
    }

    private static void printMenu() {
        System.out.println("================ EMERGENCY DISPATCH SYSTEM ================");
        System.out.println("1. Add Response Unit");
        System.out.println("2. Remove Response Unit");
        System.out.println("3. Report New Incident");
        System.out.println("4. Remove Incident");
        System.out.println("5. Find Response Unit");
        System.out.println("6. Find Incident");
        System.out.println("7. List All Response Units");
        System.out.println("8. List All Incidents");
        System.out.println("9. Preview Dispatch Candidates");
        System.out.println("10. Dispatch Best Unit");
        System.out.println("11. Resolve Incident");
        System.out.println("12. Refuel Fuel-Powered Units");
        System.out.println("13. Recharge Battery-Powered Units");
        System.out.println("14. Refill Water Carriers");
        System.out.println("15. Restock Supply Carriers");
        System.out.println("16. Generate System Report");
        System.out.println("17. Display Unserviceable Incidents");
        System.out.println("18. Save State");
        System.out.println("19. Load State");
        System.out.println("20. Exit");
        System.out.println("===========================================================");
        System.out.print("Enter choice: ");
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        return Double.parseDouble(sc.nextLine().trim());
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(sc.nextLine().trim());
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static void addUnit() {
        String type = readLine("Type (AMBULANCE, FIREENGINE, REPAIRVAN, SEARCHDRONE): ").toUpperCase();
        String id = readLine("ID: ");
        String name = readLine("Name: ");
        double maxSpeed = readDouble("Max speed: ");

        ResponseUnit unit;
        switch (type) {
            case "AMBULANCE":
                unit = new Ambulance(id, name, maxSpeed, readDouble("Traffic factor (>=1.0): "));
                break;
            case "FIREENGINE":
                unit = new FireEngine(id, name, maxSpeed, readDouble("Traffic factor (>=1.0): "));
                break;
            case "REPAIRVAN":
                unit = new RepairVan(id, name, maxSpeed, readDouble("Traffic factor (>=1.0): "));
                break;
            case "SEARCHDRONE":
                unit = new SearchDrone(id, name, maxSpeed);
                break;
            default:
                System.out.println("Unsupported unit type: " + type);
                return;
        }
        manager.addUnit(unit);
        System.out.println("Unit added: " + id);
    }

    private static void removeUnit() {
        manager.removeUnit(readLine("Unit ID to remove: "));
        System.out.println("Unit removed.");
    }

    private static void reportIncident() {
        String type = readLine("Type (MEDICAL, FIRE, INFRASTRUCTURE, SEARCH): ").toUpperCase();
        String id = readLine("ID: ");
        String description = readLine("Description: ");
        double distance = readDouble("Distance from base: ");
        int severity = readInt("Severity (1-5): ");

        Incident incident;
        switch (type) {
            case "MEDICAL":
                incident = new MedicalIncident(id, description, distance, severity,
                        readInt("Patient count: "), readInt("Critical patients: "));
                break;
            case "FIRE":
                incident = new FireIncident(id, description, distance, severity,
                        readDouble("Affected area: "), readLine("Hazardous material (true/false): ").equalsIgnoreCase("true"));
                break;
            case "INFRASTRUCTURE":
                incident = new InfrastructureIncident(id, description, distance, severity,
                        readInt("Affected users: "), readLine("Critical service (true/false): ").equalsIgnoreCase("true"));
                break;
            case "SEARCH":
                incident = new SearchIncident(id, description, distance, severity,
                        readInt("Missing persons: "), readDouble("Search area: "));
                break;
            default:
                System.out.println("Unsupported incident type: " + type);
                return;
        }
        manager.addIncident(incident);
        System.out.println("Incident added: " + id);
    }

    private static void removeIncident() {
        manager.removeIncident(readLine("Incident ID to remove: "));
        System.out.println("Incident removed.");
    }

    private static void findUnit() {
        ResponseUnit unit = manager.findUnit(readLine("Unit ID: "));
        if (unit == null) System.out.println("Not found.");
        else unit.displayInfo();
    }

    private static void findIncident() {
        Incident incident = manager.findIncident(readLine("Incident ID: "));
        if (incident == null) System.out.println("Not found.");
        else incident.displayInfo();
    }

    private static void listUnits() {
        for (int i = 0; i < 50; i++) {
            ResponseUnit u = manager.findUnitByIndex(i);
            if (u == null) break;
            u.displayInfo();
            System.out.println("---");
        }
    }

    private static void listIncidents() {
        for (int i = 0; i < 100; i++) {
            Incident inc = manager.findIncidentByIndex(i);
            if (inc == null) break;
            inc.displayInfo();
            System.out.println("---");
        }
    }

    private static void previewDispatch() {
        manager.displayDispatchCandidates(readLine("Incident ID: "));
    }

    private static void dispatchBest() {
        ResponseUnit unit = manager.dispatchBestUnit(readLine("Incident ID: "));
        System.out.println("Dispatched: " + unit.getId());
    }

    private static void resolveIncident() {
        manager.resolveIncident(readLine("Incident ID: "));
        System.out.println("Incident resolved.");
    }

    private static void refuelAll() {
        manager.refuelAll(readDouble("Refuel amount: "));
    }

    private static void rechargeAll() {
        manager.rechargeAll(readDouble("Recharge amount: "));
    }

    private static void refillWater() {
        manager.refillAllWater(readDouble("Water refill amount: "));
    }

    private static void restockSupplies() {
        manager.restockAllSupplies(readInt("Supply restock amount: "));
    }

    private static void saveState() {
        manager.saveState(readLine("Save file prefix: "));
        System.out.println("State saved.");
    }

    private static void loadState() {
        manager.loadState(readLine("Load file prefix: "));
        System.out.println("State loaded.");
    }
}