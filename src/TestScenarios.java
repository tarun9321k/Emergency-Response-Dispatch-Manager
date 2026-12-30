import dispatch.DispatchManager;
import dispatch.DispatchPolicy;
import units.*;
import incidents.*;
import exceptions.*;
import units.SecurityUnit;
import incidents.SecurityIncident;

public class TestScenarios {

    public static void main(String[] args) {
        test1_HeterogeneousArray();
        test2_DuplicateId();
        test3_FullArray();
        test4_ArrayRemoval();
        test5_Search();
        test6_DispatchSelection();
        test7_Tie();
        test8_InsufficientTravelResource();
        test9_InsufficientOperationalResource();
        test10_BusyUnit();
        test11_UnserviceableIncident();
        test12_and_13_ResolutionAndRedispatch();
        test14_Persistence();
        test15_IndividualExtension();
    }

    private static void header(String title) {
        System.out.println("\n===== " + title + " =====");
    }

    // ---------- Test 1: Heterogeneous Array ----------
    private static void test1_HeterogeneousArray() {
        header("Test 1 — Heterogeneous Array");
        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U01", "Ambulance 1", 80, 1.1));
        m.addUnit(new FireEngine("U02", "Engine 1", 70, 1.2));
        m.addUnit(new RepairVan("U03", "Repair 1", 75, 1.0));
        m.addUnit(new SearchDrone("U04", "Drone 1", 60));

        // Same loop, same reference type, different runtime behaviour each time
        for (int i = 0; i < 4; i++) {
            ResponseUnit unit = m.findUnitByIndex(i);
            System.out.println(unit.getId() + " capability=" + unit.getCapability()
                    + " arrivalTime(10km)=" + unit.estimateArrivalTime(10));
        }
    }

    // ---------- Test 2: Duplicate ID ----------
    private static void test2_DuplicateId() {
        header("Test 2 — Duplicate ID");
        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U01", "Ambulance 1", 80, 1.1));
        try {
            m.addUnit(new FireEngine("U01", "Engine 1", 70, 1.2));
            System.out.println("ERROR: duplicate was not rejected");
        } catch (DuplicateIdException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        }
    }

    // ---------- Test 3: Full Array ----------
    private static void test3_FullArray() {
        header("Test 3 — Full Array");
        DispatchManager m = new DispatchManager(2, 5); // capacity of 2 units, for this test only
        m.addUnit(new Ambulance("U01", "Ambulance 1", 80, 1.1));
        m.addUnit(new FireEngine("U02", "Engine 1", 70, 1.2));
        try {
            m.addUnit(new RepairVan("U03", "Repair 1", 75, 1.0));
            System.out.println("ERROR: overflow was not rejected");
        } catch (InvalidOperationException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        }
    }

    // ---------- Test 4: Array Removal ----------
    private static void test4_ArrayRemoval() {
        header("Test 4 — Array Removal");
        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U01", "A", 80, 1.1));
        m.addUnit(new FireEngine("U02", "B", 70, 1.2));
        m.addUnit(new RepairVan("U03", "C", 75, 1.0));
        m.addUnit(new SearchDrone("U04", "D", 60));

        m.removeUnit("U02"); // remove from the middle

        System.out.println("Remaining units, contiguous from index 0:");
        for (int i = 0; i < 3; i++) {
            System.out.println("  index " + i + " -> " + m.findUnitByIndex(i).getId());
        }
    }

    // ---------- Test 5: Search ----------
    private static void test5_Search() {
        header("Test 5 — Search");
        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U01", "A", 80, 1.1));

        ResponseUnit found = m.findUnit("U01");
        System.out.println("Existing ID: " + (found == null ? "not found" : found.getId()));

        ResponseUnit missing = m.findUnit("U99");
        System.out.println("Non-existing ID: " + (missing == null ? "not found (correct)" : missing.getId()));
    }

    // ---------- Test 6: Dispatch Selection ----------
    private static void test6_DispatchSelection() {
        header("Test 6 — Dispatch Selection");
        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U01", "Slow Ambulance", 40, 1.5));  // worse arrival time
        m.addUnit(new Ambulance("U02", "Fast Ambulance", 100, 1.0)); // better arrival time
        m.addIncident(new MedicalIncident("I01", "Accident", 20, 3, 1, 0));

        ResponseUnit dispatched = m.dispatchBestUnit("I01");
        System.out.println("Dispatched: " + dispatched.getId() + " (expected U02, the faster unit)");
    }

    // ---------- Test 7: Tie ----------
    private static void test7_Tie() {
        header("Test 7 — Tie");
        DispatchManager m = new DispatchManager();
        // Identical speed, traffic factor, and starting fuel -> identical dispatch scores
        m.addUnit(new Ambulance("U07", "Ambulance 7", 80, 1.0));
        m.addUnit(new Ambulance("U04", "Ambulance 4", 80, 1.0));
        m.addIncident(new MedicalIncident("I01", "Accident", 20, 3, 1, 0));

        ResponseUnit dispatched = m.dispatchBestUnit("I01");
        System.out.println("Dispatched: " + dispatched.getId() + " (expected U04, lexicographically smaller)");
    }

    // ---------- Test 8: Insufficient Travel Resource ----------
    private static void test8_InsufficientTravelResource() {
        header("Test 8 — Insufficient Travel Resource");
        DispatchManager m = new DispatchManager();
        Ambulance a = new Ambulance("U01", "Low Fuel Ambulance", 80, 1.0);
        a.restoreFuelLevel(2); // not enough for the round trip
        m.addUnit(a);
        m.addIncident(new MedicalIncident("I01", "Accident", 30, 3, 1, 0));

        try {
            m.dispatchBestUnit("I01");
            System.out.println("ERROR: dispatch should have failed");
        } catch (NoSuitableUnitException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        }
    }

    // ---------- Test 9: Insufficient Operational Resource ----------
    private static void test9_InsufficientOperationalResource() {
        header("Test 9 — Insufficient Operational Resource");

        // Water
        DispatchManager m1 = new DispatchManager();
        FireEngine f = new FireEngine("U01", "Low Water Engine", 70, 1.0);
        f.restoreWaterLevel(50); // far less than a severity-4 fire needs
        m1.addUnit(f);
        m1.addIncident(new FireIncident("I01", "Warehouse fire", 10, 4, 100, false));
        try {
            m1.dispatchBestUnit("I01");
            System.out.println("ERROR: water shortage should have blocked dispatch");
        } catch (NoSuitableUnitException e) {
            System.out.println("Water shortage correctly rejected: " + e.getMessage());
        }

        // Patient capacity
        DispatchManager m2 = new DispatchManager();
        m2.addUnit(new Ambulance("U02", "Ambulance", 80, 1.0)); // capacity 4
        m2.addIncident(new MedicalIncident("I02", "Multi-casualty", 10, 3, 5, 0)); // needs 5
        try {
            m2.dispatchBestUnit("I02");
            System.out.println("ERROR: patient capacity shortage should have blocked dispatch");
        } catch (NoSuitableUnitException e) {
            System.out.println("Patient capacity shortage correctly rejected: " + e.getMessage());
        }
    }

    // ---------- Test 10: Busy Unit ----------
    private static void test10_BusyUnit() {
        header("Test 10 — Busy Unit");
        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U01", "Only Ambulance", 80, 1.0));
        m.addIncident(new MedicalIncident("I01", "First accident", 10, 3, 1, 0));
        m.addIncident(new MedicalIncident("I02", "Second accident", 10, 3, 1, 0));

        m.dispatchBestUnit("I01"); // U01 becomes unavailable

        try {
            m.dispatchBestUnit("I02");
            System.out.println("ERROR: busy unit should not have been reused");
        } catch (NoSuitableUnitException e) {
            System.out.println("Correctly rejected (unit busy): " + e.getMessage());
        }
    }

    // ---------- Test 11: Unserviceable Incident ----------
    private static void test11_UnserviceableIncident() {
        header("Test 11 — Unserviceable Incident");
        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U01", "Ambulance", 80, 1.0)); // no SEARCH capability at all
        m.addIncident(new SearchIncident("I01", "Missing hiker", 15, 3, 1, 20));

        m.displayUnserviceableIncidents(); // should list I01
    }

    // ---------- Test 12 & 13: Resolution + Redispatch ----------
    private static void test12_and_13_ResolutionAndRedispatch() {
        header("Test 12 — Incident Resolution");
        DispatchManager m = new DispatchManager();
        Ambulance a = new Ambulance("U01", "Ambulance", 80, 1.0);
        m.addUnit(a);
        m.addIncident(new MedicalIncident("I01", "Accident", 10, 3, 1, 0));

        m.dispatchBestUnit("I01");
        System.out.println("Before resolve -> available: " + a.isAvailable()
                + ", completed: " + a.getCompletedIncidents());

        m.resolveIncident("I01");
        System.out.println("After resolve  -> available: " + a.isAvailable()
                + ", completed: " + a.getCompletedIncidents()
                + ", incident status: " + m.findIncident("I01").getStatus());

        header("Test 13 — Redispatch");
        m.addIncident(new MedicalIncident("I02", "Second accident", 12, 2, 1, 0));
        ResponseUnit redispatched = m.dispatchBestUnit("I02");
        System.out.println("Redispatched " + redispatched.getId() + " to I02 (unit was reused successfully)");
    }

    // ---------- Test 14: Persistence ----------
    private static void test14_Persistence() {
        header("Test 14 — Persistence");
        DispatchManager original = new DispatchManager();
        original.addUnit(new Ambulance("U01", "Ambulance", 80, 1.0));
        original.addUnit(new FireEngine("U02", "Engine", 70, 1.2));
        original.addUnit(new SecurityUnit("U03", "Patrol Unit", 90, 1.1));           // <-- added
        original.addIncident(new MedicalIncident("I01", "Accident", 10, 3, 2, 1));
        original.addIncident(new FireIncident("I02", "Fire", 15, 4, 200, true));
        original.addIncident(new SecurityIncident("I03", "Break-in", 8, 3, 4, false)); // <-- added

        original.saveState("sample");
        System.out.println("Saved. Report before reload:\n" + original.generateReport());

        DispatchManager reloaded = new DispatchManager();
        reloaded.loadState("sample");
        System.out.println("Report after reload:\n" + reloaded.generateReport());
    }
    // ---------- Test 15: Individual Extension (Security Response) ----------
    private static void test15_IndividualExtension() {
        header("Test 15 — Individual Extension (Security Response)");

        // Successful dispatch: adequate fuel and equipment
        DispatchManager m1 = new DispatchManager();
        m1.addUnit(new SecurityUnit("U01", "Patrol Unit 1", 90, 1.1));
        m1.addIncident(new SecurityIncident("I01", "Break-in reported", 8, 3, 4, false));

        ResponseUnit dispatched = m1.dispatchBestUnit("I01");
        System.out.println("Successful dispatch: " + dispatched.getId() + " sent to I01");

        // Unsuccessful dispatch: insufficient equipment kits for the incident's workload
        DispatchManager m2 = new DispatchManager();
        SecurityUnit lowSupplyUnit = new SecurityUnit("U02", "Patrol Unit 2", 90, 1.1);
        lowSupplyUnit.restoreSupplyLevel(1); // only 1 kit available
        m2.addUnit(lowSupplyUnit);
        m2.addIncident(new SecurityIncident("I02", "Armed robbery", 10, 5, 10, true)); // needs 5 kits

        try {
            m2.dispatchBestUnit("I02");
            System.out.println("ERROR: dispatch should have failed due to insufficient equipment");
        } catch (NoSuitableUnitException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        }
    }
}