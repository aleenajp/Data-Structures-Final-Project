// =============================
// File: HospitalQueue.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// Aleena Peter
// =============================
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

/**
 * The hospital's data:
 *  - waiting:    patients waiting for treatment, in triage order (PriorityQueue)
 *  - registered: every patient ever registered, in registration order (ArrayList)
 *  - discharged: treated patients, in the order they were treated (LinkedList)
 */
public class HospitalQueue {
    private final PriorityQueue<Patient> waiting;
    private final ArrayList<Patient> registered;
    private final LinkedList<Patient> discharged;

    public HospitalQueue() {
        this.waiting = new PriorityQueue<>(new TriageComparator());
        this.registered = new ArrayList<>();
        this.discharged = new LinkedList<>();
    }

    /** Registers and queues a patient. Returns false if the ID is already registered. */
    public boolean registerPatient(Patient p) {
        Objects.requireNonNull(p);
        if (findById(p.getId()) != null) return false;
        registered.add(p);
        waiting.add(p);
        return true;
    }

    /** Linear search of all registered patients by ID. Returns null if not found. */
    public Patient findById(String id) {
        for (Patient p : registered) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    /** Returns the next patient to treat without removing them, or null if none. */
    public Patient peekNext() {
        return waiting.peek();
    }

    /** Removes the next patient, records the discharge, and returns them (null if none). */
    public Patient treatNext() {
        Patient p = waiting.poll();
        if (p != null) {
            p.markDischarged();
            discharged.add(p);
        }
        return p;
    }

    /** Changes a waiting patient's severity and re-positions them in the queue. */
    public boolean updateSeverity(String patientId, int newSeverity) {
        Patient p = findById(patientId);
        if (p == null) return false;
        boolean removed = waiting.remove(p);
        p.setSeverity(newSeverity);
        if (removed) waiting.add(p);
        return true;
    }

    /** Removes all patients. Useful before loading saved state (Feature 8). */
    public void clear() {
        waiting.clear();
        registered.clear();
        discharged.clear();
    }

    public List<Patient> waitingSnapshot() { return new ArrayList<>(waiting); }
    public List<Patient> registeredSnapshot() { return new ArrayList<>(registered); }
    public List<Patient> dischargedSnapshot() { return new ArrayList<>(discharged); }
    public int waitingSize() { return waiting.size(); }
    public int registeredSize() { return registered.size(); }
    public int dischargedSize() { return discharged.size(); }

    // =============================================================
    // REQUIRED FEATURES - complete each method below.
    // You may add helper methods, fields and classes.
    // =============================================================

    /**
     * Feature 1: Search by name.
     * Returns every patient (waiting or discharged) whose name contains
     * the given text, ignoring case.
     * Big-O: TODO - state it here and explain why.
     */
    public List<Patient> searchByName(String text) {
        List<Patient> results = new ArrayList<>();
        for (Patient p : registered) {
            if (p.getName().toLowerCase().contains(text.toLowerCase())) {
                results.add(p);
            }
        }
        return results;
    }

    /**
     * Feature 3: Top 3 most severe.
     * Returns the next (up to) 3 patients in triage order
     * WITHOUT removing them from the waiting queue.
     */
    public List<Patient> topThree() {

        List<Patient> top = new ArrayList<>();
        PriorityQueue <Patient> copyWaiting = new PriorityQueue<>(waiting);

        for (int i = 0; i < 3; i++) {
            top.add(copyWaiting.poll());
        }
        return top;
    }

    /**
     * Feature 4: Queue summary.
     * Print total waiting, total discharged, average severity of waiting
     * patients, the count at each severity level 1-5 (use an int[5] array
     * of counters), and the longest current wait in minutes.
     */
    public void printSummary() {
        System.out.println("The total number of waiting patients is: " + waiting.size());
        System.out.println("The total number of discharged patients is: " + discharged.size());

        int totalSeverity = 0;
        int [] severityCounts = new int[5];
        double currentTime = System.currentTimeMillis();
        double longestWait = 0;

        if (waiting.size() == 0) {
            System.out.println("The waiting room is empty at the moment.");
            return;
        }

        for (Patient p : waiting) {
            int currentSeverity = p.getSeverity();
            totalSeverity += currentSeverity;

            if (currentSeverity >= 1 && currentSeverity <=5) {
                severityCounts[currentSeverity - 1]++;
            }

            double timeWaited = (currentTime - p.getArrivalEpoch()) / 60000;
            if (timeWaited > longestWait) {
                longestWait = timeWaited;

            }
        }

        double avgSeverity = (double)totalSeverity / waiting.size();
        System.out.println("The average severity is: " + avgSeverity);
        System.out.println("The severity counts are: ");
        for (int severityTotalCounts : severityCounts) {
            System.out.println(severityTotalCounts);
        }
        System.out.println("The longest wait time was: " + longestWait);
    }

    /**
     * Feature 6: CSV export.
     * Write the discharge log to a CSV file with this header row:
     * id,name,severity,symptoms,arrival,discharged
     */
    public void exportDischargedCsv(String fileName) throws IOException {
        PrintWriter daWriter = null;
        File csvOutputFile = new File(fileName);

        try {
            daWriter = new PrintWriter(csvOutputFile);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }


        daWriter.println("ID,Name,Severity,Symptoms,Arrival,Discharged");

        for (Patient p : discharged) {
            daWriter.println(
                    p.getId() + "," + p.getName() + "," + p.getSeverity() + "," + p.getSymptoms() + "," + p.getArrivalEpoch() + "," + p.getDischargedEpoch());
        }
        daWriter.close();

        System.out.println("Your CSV was exported to " + csvOutputFile.getAbsolutePath());
    }

    /**
     * Feature 9: Sorted discharge log.
     * Return the discharged patients sorted by name using a sorting
     * algorithm your team writes (insertion, selection or merge sort).
     * Do NOT use Collections.sort or List.sort.
     * Big-O: TODO - state it here and explain why.
     */
    public List<Patient> dischargedSortedByName() {
        List<Patient> copy = new ArrayList<>(discharged);
        for (int i = 0; i < copy.size() - 1 ; i++) {

            int smallestIdx = i;

            for (int j = i + 1; j < copy.size(); j++) {
                if (copy.get(j).getName().compareToIgnoreCase(copy.get(smallestIdx).getName()) < 0) {
                    smallestIdx = j;
                }
            }
            Patient temp = copy.get(i);
            copy.set(i, copy.get(smallestIdx));
            copy.set(smallestIdx, temp);

        }


        return copy;
    }

    // EXTRA CREDIT (optional): several doctors treating patients at once (threads).
}
