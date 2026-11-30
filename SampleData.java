// =============================
// File: SampleData.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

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
    // this will create the next patient ID.
    private static String getNextID(){
        return String.format("P%04d", nextNumber++);
    }
    // EXTRA CREDIT: This will create a group of high-severity patients during an emergency surge
    public static List<Patient> emergencySurge(Random r, int count){
        List<Patient> patients = new ArrayList<>();

        if(count <=0){
            return patients;
        }
        for(int i = 0; i< count; i++){
            String id = getNextID();
            String name = Names[r.nextInt (NAMES.length)];

            //Emergency patients have severity 4 or 5
            int severity = 4 + r.nextInt(2);

            String symptoms = SYMPTOMS[r.nextInt(SYMPTOMS.length)];

            patients.add(new Patient(id,name,severity, symptoms));
        }
        return patients;
    }
    
    // EXTRA CREDIT: Imports patients from a CSV file 
    // CSV columns: id,name,severity, symptoms
    public static List<Patient> importPatientsFromCSV(String fileName){
        List<Patient> patients = new ArrayList<>();

        
