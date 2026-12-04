// =============================
// File: HospitalQueue.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// Aleena Peter
// =============================
//importing all packages needed for the code.
import java.util.*;
import java.io.*;

//pre-made sample code is below!
/**
 * The hospital's data:
 *  - waiting:    patients waiting for treatment, in triage order (PriorityQueue)
 *  - registered: every patient ever registered, in registration order (ArrayList)
 *  - discharged: treated patients, in the order they were treated (LinkedList)
 */
public class HospitalQueue{
    private final PriorityQueue<Patient> waiting; //priority queue for waiting patients so they can be ordered by severity using triage comparator.
    private final ArrayList<Patient> registered; //using a list for registered patients
    private final LinkedList<Patient> discharged; //using a linked list for discharged patients so insertions are more efficient

    public HospitalQueue() {
        this.waiting = new PriorityQueue<>(new TriageComparator()); //calls triage comparator to sort on the basis of severity.
        this.registered = new ArrayList<>();
        this.discharged = new LinkedList<>();
    }

    /** Registers and queues a patient. Returns false if the ID is already registered. */
    public boolean registerPatient(Patient p) {
        Objects.requireNonNull(p); //patient cannot be null.
        if (findById(p.getId()) != null) return false; //if the id is already present in the list.
        registered.add(p); //adding the new patient.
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
    public Patient treatNext() { //grabs the patient at the front of the queue.
        Patient p = waiting.poll();
        if (p != null) { //if the patient is not null...
            p.markDischarged(); //mark them discharged and add them to the LinkedList.
            discharged.add(p);
        }
        return p; //return the patient information.
    }

    /** Changes a waiting patient's severity and re-positions them in the queue. */
    public boolean updateSeverity(String patientId, int newSeverity) {
        Patient p = findById(patientId); //searches for the specific patient to be updated.
        if (p == null) return false; //if the patient does not exist, return false.
        boolean removed = waiting.remove(p); //temporarily removing the patient to adjust severity level.
        p.setSeverity(newSeverity); //change severity.
        if (removed) waiting.add(p); //if the patient was removed, adding them back into the priority queue.
        return true;
    }

    /** Removes all patients. Useful before loading saved state (Feature 8). */
    public void clear() { //clearing all the data structures.
        waiting.clear();
        registered.clear();
        discharged.clear();
    }

    //returning the current structures as lists for a snapshot.
    public List<Patient> waitingSnapshot() { return new ArrayList<>(waiting); }
    public List<Patient> registeredSnapshot() { return new ArrayList<>(registered); }
    public List<Patient> dischargedSnapshot() { return new ArrayList<>(discharged); }

    //finding the length of all the lines.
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
     * Big-O: O(n). This is because this method searches in a linear manner, so the method will take as long as the list given to
     * it in its worst case scenario.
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

        List<Patient> topThree = new ArrayList<>(); //making a new list to store the top three severe pati
        PriorityQueue <Patient> copyWaiting = new PriorityQueue<>(waiting); //making a copy of the existing waiting queue so that we don't
        //alter the original queue.

        for (int i = 0; i < 3; i++) { //adding the first three patients. since they have already been sorted by triage comparator, they are in order.
            topThree.add(copyWaiting.poll());
        }
        return topThree; //returning the list.
    }

    /**
     * Feature 4: Queue summary.
     * Print total waiting, total discharged, average severity of waiting
     * patients, the count at each severity level 1-5 (use an int[5] array
     * of counters), and the longest current wait in minutes.
     */
    public void printSummary() {
        //printing the size of the waiting and discharged lists.

        int totalSeverity = 0; //total variable for calculating the average.
        int [] severityCounts = new int[5]; //used to count how many times a certain severity appears. making it new int[5] makes a list with 5 elements.
        double currentTime = System.currentTimeMillis(); //current time is gathered from the system.
        double longestWait = 0; //will store the longest wait time.

        if (waiting.size() == 0) { //if the waiting room is empty?
            System.out.println("The waiting room is empty at the moment.");
            return;
        } else {
            System.out.println("The total number of waiting patients is: " + waiting.size());
        }

        if (discharged.size() == 0) { //if no patients have been discharged?
            System.out.println("No patients have been discharged yet.");
        } else {
            System.out.println("The total number of discharged patients is: " + discharged.size());
        }

        for (Patient p : waiting) {
            int currentSeverity = p.getSeverity(); //adding the severity of the current patient to the running total.
            totalSeverity += currentSeverity;

            if (currentSeverity >= 1 && currentSeverity <=5) { //as long as the severity of the patient is valid
                severityCounts[currentSeverity - 1]++; //add it to its respecitve count. ex: if the severity is 4, the third element gets incremented (which represents severity level 4).
            }

            double timeWaited = (currentTime - p.getArrivalEpoch()) / 60000; //subtract current time from the time they arrived and divide by 60000 to get appx time in minutes.
            if (timeWaited > longestWait) { //if the time the patient waited is longer than the current longest wait,
                longestWait = timeWaited; //that patient becomes the patient who has waited for the longest.

            }
        }

        double avgSeverity = (double)totalSeverity / waiting.size(); //calculating the average severity
        System.out.println("The average severity is: " + avgSeverity);
        System.out.println("The severity counts are: ");
        for(int i = 1; i <= 5; i++) {
            System.out.println("Severity level: " + i + " has a count of " + severityCounts[i-1]);
        }
        System.out.printf("The longest wait time was: %.2f minutes.\n", longestWait);
    }

    /**
     * Feature 6: CSV export.
     * Write the discharge log to a CSV file with this header row:
     * id,name,severity,symptoms,arrival,discharged
     */
    public void exportDischargedCsv(String fileName) throws IOException { //using the PrintWriter package to create the CSV file.
        //PrintWriter allows us to write formatted text to files!
        File csvOutputFile = new File(fileName); //creating the new file under the name the user provides.

        try (PrintWriter myWriter = new PrintWriter(csvOutputFile)) {
            myWriter.println("ID,Name,Severity,Symptoms,Arrival,Discharged"); //write the header to the new file

            for (Patient p : discharged) { //going through the patients in the discharged list.
                myWriter.println( //adding their ID, name, severity, symptoms, arrival, and discharge time to match the header.
                        p.getId() + "," + p.getName() + "," + p.getSeverity() + "," + p.getSymptoms() + "," + p.getArrivalEpoch() + "," + p.getDischargedEpoch());
            }
            myWriter.close(); //after adding all the discharged patients, close the current working file.
            System.out.println("Your CSV was exported to " + csvOutputFile.getAbsolutePath()); //print the path of the file so the user can actually find it.
        }
    }

    /**
     * Feature 9: Sorted discharge log.
     * Return the discharged patients sorted by name using a sorting
     * algorithm your team writes (insertion, selection or merge sort).
     * Do NOT use Collections.sort or List.sort.
     *
     * Big-O: This has a big O of O(n^2). This is because our method uses a selection sort to arrange its elements.
     * due to the nested for-loop, this will cause the processing time to be squared of whatever the input was
     * (as a worst case scenario).
     */
    public List<Patient> dischargedSortedByName() {
        List<Patient> copy = new ArrayList<>(discharged); //make a copy of the discharged LinkedList as a regular list.
        for (int i = 0; i < copy.size() - 1 ; i++) { //going through the copied list.

            int smallestIdx = i; //starting at index 0...

            for (int j = i + 1; j < copy.size(); j++) { //inner loop, jumps to index 1 first for comparison.
                if (copy.get(j).getName().compareToIgnoreCase(copy.get(smallestIdx).getName()) < 0) { //comparing the names (ignoring case to
                    //prevent errors) and returning 0 if the working index is 'smaller' than index 0.
                    smallestIdx = j; //the smallest name is now the one at the working index.
                }
            }
            Patient temp = copy.get(i);  //creating a temporary Patient object placeholder.
            copy.set(i, copy.get(smallestIdx)); //index 0  gets assigned the 'smallest name'
            copy.set(smallestIdx, temp); // the index where the smallest name was found gets swapped with the name that was originally at index 0.

        }


        return copy;
        //return the final sorted list.
    }

    // EXTRA CREDIT (optional): several doctors treating patients at once (threads).
}
