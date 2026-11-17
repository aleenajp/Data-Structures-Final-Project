// =============================
// File: SampleData.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================
import java.util.Random;

/** Generates random patients for seeding and benchmarks. */
public class SampleData {
    private static final String[] NAMES = {
            "Ava", "Noah", "Olivia", "Liam", "Emma", "Mason", "Sophia", "Ethan", "Isabella", "Logan"
    };
    private static final String[] SYMPTOMS = {
            "Headache", "Chest pain", "Shortness of breath", "Fever", "Dizziness", "Abdominal pain", "Nausea"
    };

    private static int nextNumber = 1;

    /** Returns a random patient with a unique ID such as "P0001". */
    public static Patient randomPatient(Random r) {
        String id = String.format("P%04d", nextNumber++);
        String name = NAMES[r.nextInt(NAMES.length)];
        int severity = 1 + r.nextInt(5);
        String symptoms = SYMPTOMS[r.nextInt(SYMPTOMS.length)];
        return new Patient(id, name, severity, symptoms);
    }

    // Nothing required in this file.
    // EXTRA CREDIT (optional): an emergency surge generator; import patients from a CSV file.
}
