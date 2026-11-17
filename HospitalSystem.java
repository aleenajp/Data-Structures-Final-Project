// =============================================
// File: HospitalSystem.java (Main)
// COSC 2351 Final Project: Hospital Patient Queue Management System
// Team: <Your Team Name>
// Members: <names>
// Java 17+
// =============================================
// PROJECT REQUIREMENTS CHECKLIST (see the project description for details)
//
// REQUIRED FEATURES (5 points each):
// [ ]  1. Search by name                - HospitalQueue.searchByName
// [ ]  2. Report line                   - Patient.toReportString
// [ ]  3. Top 3 most severe             - HospitalQueue.topThree
// [ ]  4. Queue summary                 - HospitalQueue.printSummary
// [ ]  5. Treatment session             - HospitalSystem.treatmentSession
// [ ]  6. CSV export                    - HospitalQueue.exportDischargedCsv
// [ ]  7. Save state                    - HospitalSystem.saveState
// [ ]  8. Load state                    - HospitalSystem.loadState
// [ ]  9. Sorted discharge log          - HospitalQueue.dischargedSortedByName
// [ ] 10. Benchmark comparison          - HospitalSystem.benchmark
//
// INPUT VALIDATION AND ERROR HANDLING (10 points):
// [ ] The program never crashes on bad input or a bad file.
//     Note: Integer.parseInt below currently crashes on non-numeric input.
//
// EXTRA CREDIT (optional, up to +10): list your choices in README.txt.
//
// DELIVERABLES: .java files, technical report (PDF), saved-state file,
// exported CSV, README.txt, presentation slides.
// =============================================
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Scanner;

public class HospitalSystem {
    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        HospitalQueue hq = new HospitalQueue();
        seed(hq, 10);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = SC.nextLine().trim();
            switch (choice) {
                case "1" -> register(hq);
                case "2" -> showNext(hq);
                case "3" -> treatNext(hq);
                case "4" -> updateSeverity(hq);
                case "5" -> showStatus(hq);
                case "6" -> searchByName(hq);
                case "7" -> showTopThree(hq);
                case "8" -> hq.printSummary();
                case "9" -> treatmentSession(hq);
                case "10" -> showSortedDischarged(hq);
                case "11" -> exportCsv(hq);
                case "12" -> saveState(hq);
                case "13" -> loadState(hq);
                case "14" -> benchmark();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
        System.out.println("Exiting system. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n=== Hospital Triage System ===");
        System.out.println(" 1) Register patient");
        System.out.println(" 2) Peek next patient");
        System.out.println(" 3) Treat next patient");
        System.out.println(" 4) Update severity");
        System.out.println(" 5) Show queue status");
        System.out.println(" 6) Search patients by name");
        System.out.println(" 7) Show top 3 most severe");
        System.out.println(" 8) Queue summary");
        System.out.println(" 9) Run treatment session");
        System.out.println("10) Show discharge log sorted by name");
        System.out.println("11) Export discharge log to CSV");
        System.out.println("12) Save system state");
        System.out.println("13) Load system state");
        System.out.println("14) Run benchmark comparison");
        System.out.println(" 0) Exit");
        System.out.print("Choose: ");
    }

    // -------------------------------------------------------------
    // Provided features (add input validation to these too)
    // -------------------------------------------------------------

    private static void register(HospitalQueue hq) {
        System.out.print("ID: ");
        String id = SC.nextLine().trim();
        System.out.print("Name: ");
        String name = SC.nextLine().trim();
        System.out.print("Severity (1..5): ");
        int sev = Integer.parseInt(SC.nextLine().trim()); // TODO: validation
        System.out.print("Symptoms (optional): ");
        String s = SC.nextLine().trim();
        Patient p = new Patient(id, name, sev, s.isEmpty() ? null : s);
        boolean ok = hq.registerPatient(p);
        System.out.println(ok ? "Registered and queued." : "Patient id already exists.");
    }

    private static void showNext(HospitalQueue hq) {
        Patient p = hq.peekNext();
        System.out.println(p == null ? "Queue empty." : ("Next: " + p));
    }

    private static void treatNext(HospitalQueue hq) {
        Patient p = hq.treatNext();
        System.out.println(p == null ? "Queue empty." : ("Treated: " + p));
    }

    private static void updateSeverity(HospitalQueue hq) {
        System.out.print("Patient ID: ");
        String id = SC.nextLine().trim();
        System.out.print("New Severity (1..5): ");
        int sev = Integer.parseInt(SC.nextLine().trim()); // TODO: validation
        boolean ok = hq.updateSeverity(id, sev);
        System.out.println(ok ? "Updated severity." : "Patient not found.");
    }

    private static void showStatus(HospitalQueue hq) {
        System.out.printf("Waiting: %d | Discharged: %d%n", hq.waitingSize(), hq.dischargedSize());
        List<Patient> snapshot = hq.waitingSnapshot();
        snapshot.sort(new TriageComparator());
        int i = 1;
        for (Patient p : snapshot) {
            System.out.printf("%2d) %s%n", i++, p);
        }
    }

    private static void seed(HospitalQueue hq, int n) {
        Random r = new Random(42);
        for (int i = 0; i < n; i++) {
            hq.registerPatient(SampleData.randomPatient(r));
        }
    }

    // -------------------------------------------------------------
    // Required features: menu handlers
    // -------------------------------------------------------------

    /** Feature 1 handler: prompts for text and prints matches (method is in HospitalQueue). */
    private static void searchByName(HospitalQueue hq) {
        System.out.print("Name or part of a name: ");
        String text = SC.nextLine().trim();
        List<Patient> results = hq.searchByName(text);
        if (results.isEmpty()) {
            System.out.println("No matching patients.");
        }
        for (Patient p : results) {
            System.out.println(p.toReportString());
        }
    }

    /** Feature 3 handler (method is in HospitalQueue). */
    private static void showTopThree(HospitalQueue hq) {
        List<Patient> top = hq.topThree();
        if (top.isEmpty()) {
            System.out.println("Queue empty.");
        }
        int i = 1;
        for (Patient p : top) {
            System.out.printf("%d) %s%n", i++, p.toReportString());
        }
    }

    /**
     * Feature 5: Treatment session.
     * Ask for N, treat the next N patients, then print a session report:
     * each patient treated (use toReportString), the average wait,
     * and the severities seen.
     */
    private static void treatmentSession(HospitalQueue hq) {
        // TODO: Feature 5
        System.out.println("Treatment session not implemented yet.");
    }

    /** Feature 9 handler (method is in HospitalQueue). */
    private static void showSortedDischarged(HospitalQueue hq) {
        List<Patient> sorted = hq.dischargedSortedByName();
        if (sorted.isEmpty()) {
            System.out.println("No discharged patients yet.");
        }
        for (Patient p : sorted) {
            System.out.println(p.toReportString());
        }
    }

    /** Feature 6 handler: asks for a file name and calls exportDischargedCsv. */
    private static void exportCsv(HospitalQueue hq) {
        // TODO: Feature 6 - prompt for a file name, call hq.exportDischargedCsv,
        // and catch IOException with a clear message.
        System.out.println("CSV export not implemented yet.");
    }

    /**
     * Feature 7: Save state.
     * Save all registered patients, the waiting list and the discharge log
     * to a text or CSV file (include arrival and discharge times).
     */
    private static void saveState(HospitalQueue hq) {
        // TODO: Feature 7
        System.out.println("Save not implemented yet.");
    }

    /**
     * Feature 8: Load state.
     * Restore a saved file so triage order and arrival times match what was saved.
     * Hints: hq.clear(); the Patient constructor that takes arrivalEpoch;
     * Patient.setDischargedEpoch. You may add methods to HospitalQueue.
     * If the file is missing or malformed, keep the current data.
     */
    private static void loadState(HospitalQueue hq) {
        // TODO: Feature 8
        System.out.println("Load not implemented yet.");
    }

    /**
     * Feature 10: Benchmark comparison.
     * The code below times the PriorityQueue version for one size.
     * TODO: run it for 1,000, 2,000 and 5,000 patients, add the same timing
     * for a LinkedList kept in sorted order (insert each patient at its
     * correct position; remove from the front), and print a results table.
     * Times the structures directly (not registerPatient, whose duplicate-ID
     * check is a linear search) so the real patients are not affected.
     */
    private static void benchmark() {
        Random r = new Random();
        int n = 2000;
        Patient[] patients = new Patient[n];
        for (int i = 0; i < n; i++) {
            patients[i] = SampleData.randomPatient(r);
        }

        PriorityQueue<Patient> pq = new PriorityQueue<>(new TriageComparator());
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue enqueue " + n)) {
            for (Patient p : patients) {
                pq.add(p);
            }
        }
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue dequeue " + n)) {
            while (!pq.isEmpty()) {
                pq.poll();
            }
        }

        LinkedList<Patient> sortedList = new LinkedList<>();
        // TODO: Feature 10 - time inserting each patient into sortedList at its
        // correct position, then time removing from the front; repeat for
        // 1,000, 2,000 and 5,000 patients and print a results table.
    }

    // EXTRA CREDIT (optional): JavaFX interface showing the queue.
}
