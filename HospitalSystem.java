// =============================================
// File: HospitalSystem.java (Main)
// COSC 2351 Final Project: Hospital Patient Queue Management System
// Team: Group 1
// Members: Aleena Peter, Zayexi Lule, Emily Hebert, Laura Saavedra
// Java 17+
// =============================================
// PROJECT REQUIREMENTS CHECKLIST (see the project description for details)
//
//TODO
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
import java.io.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.NumberFormat;
import java.time.Instant;
import java.util.*;

public class HospitalSystem {
    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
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
                case "15" -> importCsv(hq);
                case "16" -> emergencySurge(hq);
                case "0" -> running = false;
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
        System.out.println("The program has been terminated! ٩(ˊᗜˋ*)و ♡");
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
        System.out.println("15) Import a CSV file");
        System.out.println("16) Simulate an emergency surge of patients");
        System.out.println(" 0) Exit");
        System.out.print("Choose: ");
    }

    // -------------------------------------------------------------
    // Provided features (add input validation to these too)
    // -------------------------------------------------------------

    private static void register(HospitalQueue hq) {
        System.out.print("ID: ");
        String id = SC.nextLine().trim();
        if (id.isEmpty() || id.equals(" ")) {
            System.out.println("ID cannot be empty.");
            id = SC.nextLine().trim();
        }
        System.out.print("Name: ");
        String name = SC.nextLine().trim();
        if (name.isEmpty() || name.equals(" ")) {
            System.out.println("Name cannot be empty.");
            name = SC.nextLine().trim();
        }

        int sev = 0;
        while (true) {
            System.out.print("Severity (1..5): ");
            try {
                sev = Integer.parseInt(SC.nextLine().trim());
                if (sev <= 5 && sev >= 1) break;
                System.out.print("Please enter a severity between 1-5! ");
            } catch (NumberFormatException e) {
                System.out.println("Only a number 1-5 is allowed!");
            }
        }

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

        int sev = 0;
        while (true) {
            System.out.print("Severity (1..5): ");
            try {
                sev = Integer.parseInt(SC.nextLine().trim());
                if (sev <= 5 && sev >= 1) break;
                System.out.print("Please enter a severity between 1-5! ");
            } catch (NumberFormatException e) {
                System.out.println("Only a number 1-5 is allowed!");
            }
        }
        boolean ok = hq.updateSeverity(id, sev);
        System.out.println(ok ? "Updated severity." : "Patient not found.");
    }

    private static void showStatus(HospitalQueue hq) {
        System.out.printf("Waiting: %d | Discharged: %d%n", hq.waitingSize(), hq.dischargedSize());
        List<Patient> snapshot = hq.waitingSnapshot();
        snapshot.sort(new TriageComparator());
        int i = 1;
        for (Patient p : snapshot) {
            System.out.printf("%2d) %s%n", i++, p.toReportString());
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

    /**
     * Feature 1 handler: prompts for text and prints matches (method is in HospitalQueue).
     */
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

    /**
     * Feature 3 handler (method is in HospitalQueue).
     */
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
        if(hq.waitingSize() == 0) {
            System.out.println("There are no patients who need to be treated.");
            return;
        }

        Scanner input = new Scanner(System.in);
        int dischargeNum = 0;
        while (true) {
            try {
                System.out.println("Please enter the number of patients to treat: ");
                dischargeNum = Integer.parseInt(SC.nextLine().trim());
                if (dischargeNum > 0 && dischargeNum <= hq.waitingSize()) {
                    break;
                }
                if (dischargeNum < 0) {
                    System.out.println("Please enter a positive number! ");
                } else {
                    System.out.println("Please enter a number below " + hq.waitingSize());
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number! ");
            }
        }



        System.out.println("Session summary");
        System.out.println("---------------");

        System.out.println("Number of treated patients: " + dischargeNum);
        long avgWait = 0;
        for (int j = 0; j < dischargeNum; j++) {
            hq.treatNext();
        }
        for (int i = 0; i < dischargeNum; i++) {
            //Calculates the average wait time
            avgWait += (hq.dischargedSnapshot().get(i).getDischargedEpoch() -
                    hq.dischargedSnapshot().get(i).getArrivalEpoch()) / 60000;
            //Prints report string
            System.out.println(hq.dischargedSnapshot().get(i).toReportString());
            //Prints severity
            System.out.println("Severity: " + hq.dischargedSnapshot().get(i).getSeverity());
        }
        avgWait = avgWait / dischargeNum;
        System.out.println("Average waiting time: " + avgWait);
    }

    /**
     * Feature 9 handler (method is in HospitalQueue).
     */
    private static void showSortedDischarged(HospitalQueue hq) {
        List<Patient> sorted = hq.dischargedSortedByName();
        if (sorted.isEmpty()) {
            System.out.println("No discharged patients yet.");
        }
        for (Patient p : sorted) {
            System.out.println(p.toReportString());
        }
    }

    /**
     * Feature 6 handler: asks for a file name and calls exportDischargedCsv.
     */
    private static void exportCsv(HospitalQueue hq) throws IOException {
        String filename;
        try {
            System.out.println("Please enter a file name: ");
            Scanner input = new Scanner(System.in);
            filename = input.nextLine();
            hq.exportDischargedCsv(filename);
        } catch (Exception e) {
            System.out.println("Please enter a file name: ");
            Scanner input = new Scanner(System.in);
            filename = input.nextLine();
            hq.exportDischargedCsv(filename);
        }
        System.out.println("CSV export created under file name " + filename + ".");
    }

    /**
     * Feature 7: Save state.
     * Save all registered patients, the waiting list and the discharge log
     * to a text or CSV file (include arrival and discharge times).
     */
    private static void saveState(HospitalQueue hq) throws FileNotFoundException {
        //Creates file
        File saveStateF = new File("saveStateF.csv");
        if (saveStateF.exists()) {
            saveStateF.delete();
        }
        PrintWriter out = new PrintWriter("saveStateF.csv");

        //Adds waiting list to file
        for (int i = 0; i < hq.waitingSize(); i++) {
            out.print("w," + hq.waitingSnapshot().get(i).getId() + "," + hq.waitingSnapshot().get(i).getName() + ","
                    + hq.waitingSnapshot().get(i).getSeverity() + "," + hq.waitingSnapshot().get(i).getArrivalEpoch()
                    + "," + hq.waitingSnapshot().get(i).getSymptoms() + ",");
        }
        //Adds discharged list to file
        for (int i = 0; i < hq.dischargedSize(); i++) {
            out.print("d," + hq.dischargedSnapshot().get(i).getId() + "," + hq.dischargedSnapshot().get(i).getName() + ","
                    + hq.dischargedSnapshot().get(i).getSeverity() + "," + hq.dischargedSnapshot().get(i).getArrivalEpoch()
                    + "," + hq.dischargedSnapshot().get(i).getSymptoms() + ",");
            out.print(hq.dischargedSnapshot().get(i).getDischargedEpoch() + ",");
        }
        out.close();
        System.out.println("Session saved.");
    }

    /**
     * Feature 8: Load state.
     * Restore a saved file so triage order and arrival times match what was saved.
     * Hints: hq.clear(); the Patient constructor that takes arrivalEpoch;
     * Patient.setDischargedEpoch. You may add methods to HospitalQueue.
     * If the file is missing or malformed, keep the current data.
     */
    private static void loadState(HospitalQueue hq) throws FileNotFoundException {
        hq.clear();
        File saveState = new File("saveStateF.csv");
        Scanner loadSave = new Scanner(saveState);
        loadSave.useDelimiter(",");
        if (saveState.length() == 0) {
            System.out.println("No save state found.");
        } else {
            int count = 0;
            while (loadSave.hasNext()) {
                String letter = loadSave.next();
                if (letter.equals("w")) {
                    String id = loadSave.next();
                    String name = loadSave.next();
                    int sev = loadSave.nextInt();
                    long arrivalEpoch = loadSave.nextLong();
                    String symptom = loadSave.next();

                    Patient patient = new Patient(id, name, sev, symptom, arrivalEpoch);
                    hq.registerPatient(patient);
                } else {
                    String id = loadSave.next();
                    String name = loadSave.next();
                    int sev = loadSave.nextInt();
                    long arrivalEpoch = loadSave.nextLong();
                    String symptom = loadSave.next();
                    long dischargedEpoch = loadSave.nextLong();

                    Patient patient = new Patient(id, name, sev, symptom, arrivalEpoch);
                    patient.setDischargedEpoch(dischargedEpoch);

                    hq.registerPatient(patient);
                    hq.treatNext();
                    count++;
                }
            }
        }
        loadSave.close();
        System.out.println("Session loaded successfully.");
    }

    /**
     * Feature 10: Benchmark comparison.
     * The code below times the PriorityQueue version for one size.
     * run it for 1,000, 2,000 and 5,000 patients, add the same timing
     * for a LinkedList kept in sorted order (insert each patient at its
     * correct position; remove from the front), and print a results table.
     * Times the structures directly (not registerPatient, whose duplicate-ID
     * check is a linear search) so the real patients are not affected.
     */

    private static void benchmark() {

        double pq1000 = 0, pq2000 = 0, pq5000 = 0;
        double ll1000 = 0, ll2000 = 0, ll5000 = 0;

        Random r = new Random();
        TriageComparator comp = new TriageComparator();

        // Benchmark Comparison Priority Queue
        // Priority Queue 1000
        int n = 1000;
        Patient[] patients = new Patient[n];
        for (int i = 0; i < n; i++) {
            patients[i] = SampleData.randomPatient(r);
        }

        PriorityQueue<Patient> pq = new PriorityQueue<>(new TriageComparator());
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue enqueue " + n)) {
            try (PerformanceTimer t2 = new PerformanceTimer("PriorityQueue enqueue " + n, false)) {
                for (Patient p : patients) {
                    pq.add(p);
                }
                pq1000 = t2.elapsedMs();
            }
        }
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue dequeue " + n)) {
            try (PerformanceTimer t2 = new PerformanceTimer("PriorityQueue dequeue " + n, false)) {
                while (!pq.isEmpty()) {
                    pq.poll();
                }
            }
        }

        // Priority Queue 2000
        n = 2000;
        Patient[] patients2 = new Patient[n];
        for (int i = 0; i < n; i++) {
            patients2[i] = SampleData.randomPatient(r);
        }

        PriorityQueue<Patient> pq2 = new PriorityQueue<>(new TriageComparator());
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue enqueue " + n)) {
            try (PerformanceTimer t2 = new PerformanceTimer("PriorityQueue enqueue " + n, false)) {
                for (Patient p : patients2) {
                    pq2.add(p);
                }
                pq2000 = t2.elapsedMs();
            }
        }
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue dequeue " + n)) {
            try (PerformanceTimer t2 = new PerformanceTimer("PriorityQueue dequeue " + n, false)) {
                while (!pq2.isEmpty()) {
                    pq2.poll();
                }
            }
        }

        // Priority Queue 5000
        n = 5000;
        Patient[] patients5 = new Patient[n];
        for (int i = 0; i < n; i++) {
            patients5[i] = SampleData.randomPatient(r);
        }

        PriorityQueue<Patient> pq5 = new PriorityQueue<>(new TriageComparator());
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue enqueue " + n)) {
            try (PerformanceTimer t2 = new PerformanceTimer("PriorityQueue enqueue " + n, false)) {
                for (Patient p : patients5) {
                    pq5.add(p);
                }
                pq5000 = t2.elapsedMs();
            }
        }
        try (PerformanceTimer t = new PerformanceTimer("PriorityQueue dequeue " + n)) {
            try (PerformanceTimer t2 = new PerformanceTimer("PriorityQueue dequeue " + n, false)) {
                while (!pq5.isEmpty()) {
                    pq5.poll();
                }
            }
        }

        // Benchmark Comparison Linked List
        // Linked List 1000
        n = 1000;
        Patient[] patientsList1 = new Patient[n];
        for (int i = 0; i < n; i++) {
            patientsList1[i] = SampleData.randomPatient(r);
        }
        LinkedList<Patient> sortedList1 = new LinkedList<>();
        try (PerformanceTimer t = new PerformanceTimer("Adding " + n + " to linked list")) {
            try (PerformanceTimer t2 = new PerformanceTimer("Adding " + n + " to linked list", false)) {
                for (Patient p : patientsList1) {
                    int endOfList = sortedList1.size();
                    for (int i = 0; i < sortedList1.size(); i++) {
                        if (comp.compare(sortedList1.get(i), p) > 0) {
                            endOfList = i;
                            break;
                        }
                    }
                    sortedList1.add(endOfList, p);
                }
                ll1000 = t2.elapsedMs();
            }
        }
        try (PerformanceTimer t = new PerformanceTimer("Removing " + n + " from linked list")) {
            try (PerformanceTimer t2 = new PerformanceTimer("Removing " + n + " from linked list", false)) {
                while (!sortedList1.isEmpty()) {
                    sortedList1.remove();
                }
            }
        }

        // Linked List 2000
        n = 2000;
        Patient[] patientsList2 = new Patient[n];
        for (int i = 0; i < n; i++) {
            patientsList2[i] = SampleData.randomPatient(r);
        }
        LinkedList<Patient> sortedList2 = new LinkedList<>();
        try (PerformanceTimer t = new PerformanceTimer("Adding " + n + " to linked list")) {
            try (PerformanceTimer t2 = new PerformanceTimer("Adding " + n + " to linked list", false)) {
                for (Patient p : patientsList2) {
                    int endOfList = sortedList2.size();
                    for (int i = 0; i < sortedList2.size(); i++) {
                        if (comp.compare(sortedList2.get(i), p) > 0) {
                            endOfList = i;
                            break;
                        }
                    }
                    sortedList2.add(endOfList, p);
                }
                ll2000 = t2.elapsedMs();
            }
        }
        try (PerformanceTimer t = new PerformanceTimer("Removing " + n + " from linked list")) {
            try (PerformanceTimer t2 = new PerformanceTimer("Removing " + n + " from linked list", false)) {
                while (!sortedList2.isEmpty()) {
                    sortedList2.remove();
                }
            }
        }

        // Linked List 5000
        n = 5000;
        Patient[] patientsList5 = new Patient[n];
        for (int i = 0; i < n; i++) {
            patientsList5[i] = SampleData.randomPatient(r);
        }
        LinkedList<Patient> sortedList5 = new LinkedList<>();
        try (PerformanceTimer t = new PerformanceTimer("Adding " + n + " to linked list")) {
            try (PerformanceTimer t2 = new PerformanceTimer("Adding " + n + " to linked list", false)) {
                for (Patient p : patientsList5) {
                    int endOfList = sortedList5.size();
                    for (int i = 0; i < sortedList5.size(); i++) {
                        if (comp.compare(sortedList5.get(i), p) > 0) {
                            endOfList = i;
                            break;
                        }
                    }
                    sortedList5.add(endOfList, p);
                }
                ll5000 = t2.elapsedMs();
            }
        }
        try (PerformanceTimer t = new PerformanceTimer("Removing " + n + " from linked list")) {
            try (PerformanceTimer t2 = new PerformanceTimer("Removing " + n + " from linked list", false)) {
                while (!sortedList5.isEmpty()) {
                    sortedList5.remove();
                }
            }
        }

        System.out.println("\nBenchmark Results");
        System.out.println("-------------------------------------");
        System.out.println("Patients    PriorityQ    LinkedList");
        System.out.println("-------------------------------------");
        System.out.printf("%-11d %-12.3f %-12.3f%n", 1000, pq1000, ll1000);
        System.out.printf("%-11d %-12.3f %-12.3f%n", 2000, pq2000, ll2000);
        System.out.printf("%-11d %-12.3f %-12.3f%n", 5000, pq5000, ll5000);
    }





    //importing sample patients from an CSV
    private static void importCsv(HospitalQueue hq) {
        System.out.print("Enter CSV file name to import (ex: patients.csv): ");
        String fileName = SC.nextLine().trim();

        List<Patient> importedList = SampleData.importPatientsFromCSV(fileName);
        int addedCount = 0;

        for (Patient p : importedList) {
            if (hq.registerPatient(p)) {
                addedCount++;
            }
        }

        System.out.println("Successfully registered " + addedCount + " new patients from " + fileName + " into the queue.");
    }


    //simulate an emergency surge to produce more patients (using method from SampleData).
    private static void emergencySurge(HospitalQueue hq) {
        int count = 0;
        while (true) {
            System.out.print("Number of surge patients to add: ");
            try {
                count = Integer.parseInt(SC.nextLine().trim());
                if (count > 0) break;
                System.out.println("Please enter a number greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
        int addedCount = 0;

        List<Patient> surgePatients = SampleData.emergencySurge(new Random(), count);
        for (Patient p : surgePatients) {
            if (hq.registerPatient(p)) {
                addedCount++;
            }
        }

        System.out.println("Emergency surge complete: registered " + addedCount + " out of "+ surgePatients.size() + " patients.");
    }
}
