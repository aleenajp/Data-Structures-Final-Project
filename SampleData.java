// =============================
// File: SampleData.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================

//Random lets us generate random patient information
import java.util.Random;

// ArrayList and List let us store groups of patients
import java.util.ArrayList;
import java.util.List;
//These imports let us open and read a CSV file
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/** Generates random patients for seeding and benchmarks. */
public class SampleData {

    //List of names that can be randomly assigned to patients
    private static final String[] NAMES = {
            "Ava", "Noah", "Olivia", "Liam", "Emma", "Mason", "Sophia", "Ethan", "Isabella", "Logan"
    };
    // List of symptoms that can be randomly assigned to patients
    private static final String[] SYMPTOMS = {
            "Headache", "Chest pain", "Shortness of breath", "Fever", "Dizziness", "Abdominal pain", "Nausea"
    };

    // this line keeps track of the next patient number so IDs stay unique
    private static int nextNumber = 1;

    /** Creates one random patient for the hospital system*/
    public static Patient randomPatient(Random r) {
        
        // this Creates a ID such as P0001, P0002, ETC
        String id = String.format("P%04d", nextNumber++);

        //Picks a random name from the name list
        String name = NAMES[r.nextInt(NAMES.length)];

        // Generates a random severity between 1 and 5
        int severity = 1 + r.nextInt(5);

        // Picks a random symptom from the symptoms list
        String symptoms = SYMPTOMS[r.nextInt(SYMPTOMS.length)];

        //creates and returns the new patient 
        return new Patient(id, name, severity, symptoms);
    }

    // this will create the next unique patient ID.
    private static String getNextID(){
        return String.format("P%04d", nextNumber++);
    }
    // EXTRA CREDIT: This will create a group of high-severity patients during an emergency surge
    // to represent an emergency surge at the hospital
    public static List<Patient> emergencySurge(Random r, int count){
        List<Patient> patients = new ArrayList<>();

        // If the requested number is 0 or less it returns an empty list
        if(count <=0){
            return patients;
        }

        //Repeats until the requested number of patients is created 
        for(int i = 0; i< count; i++){

            //this gives each emergency patient a unique ID
            String id = getNextID();

            // Picks a random patient name.
            String name = NAMES [r.nextInt (NAMES.length)];

            //Emergency patients have severity 4 or 5
            // Picks a random symptom 
            int severity = 4 + r.nextInt(2);
            String symptoms = SYMPTOMS[r.nextInt(SYMPTOMS.length)];

            // Creates the patient and adds them to the list
            patients.add(new Patient(id,name,severity, symptoms));
        }

        // this will return the list of emergency patients
        return patients;
    }
    
    // EXTRA CREDIT: Imports patients from a CSV file 
    // CSV columns: id,name,severity, symptoms
    public static List<Patient> importPatientsFromCSV(String fileName){

        // this will store all the patients successfully imported from the file
        List<Patient> patients = new ArrayList<>();

        // Opens the CSV file so the program can read it and the file closes auto when finished
        try(BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;

            //this line skip the first line because it contains the column names.
            reader.readLine();

            // Reads the file one line at a time until there are no more lines
            while((line = reader.readLine()) !=null) {

                //Splits each line into four pieces using commas
                String[] data = line.split(",", -1);

                //this make sure the row has all 4 columns
                if(data.length !=4) {
                    continue;
                }

                // this gets the patient ID and removes extra spaces
                String id = data[0].trim();

                //Gets the patient name
                String name = data[1].trim();

                // this stores the severity after converting it into an integer
                int severity;

                //get the patient's symptoms
                String symptoms = data[3].trim();

                try{

                    //Converts the severity from text into a number
                    severity = Integer.parseInt(data[2].trim());

                    //Severity must be between 1 and 5.
                    // Skips the patient if the severity is outside that range
                    if (severity < 1 || severity > 5) {
                        continue;
                    }
                    //Creates a Patient object using rhe CSV info
                    //Adds the new patient to the imported patients lsit
                    Patient patient = new Patient(id, name, severity, symptoms);
                    patients.add(patient);

                } catch (NumberFormatException e){
                    //Skip rows with an invalid severity.
                    continue;
                }
            }
        } catch (IOException e) {
            //Displays an error if the file can not be opened or read
            System.out.println("Error reading CSV file: "+ e.getMessage());
        }
        //returns all the patients that were successfully imported
        return patients;
    }
}

        
