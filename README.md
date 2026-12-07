Group 1: Hospital Patient Queue Management System
Names: Aleena Peter, Emily Hebert, Laura Saavedra, Zayexi Lule

Description:
We, group 1, were assigned the problem of making an algorithm that can manage a patient queue for a hospital emergency room department. Our program organizes patients by their severity (incrementing it the longer they wait), so they may be treated. We have the following features in our algorithm: 

Search by name. 

Treat and register patients. 

Show the top 3 most severe patients. 

Display a summary of the current queue. 

Treat a user-specified amount of patients. 

Update patient severity. 

Display the discharge log sorted alphabetically. 

Export the discharge log to a CSV. 

Save and load the current system state. 

Run a benchmark comparison. 

Import a CSV file with pre-registered patients. 


To run the program, all 6 source files must be located in the SRC folder within the user's Java project. To import any CSV files, the CSV file must be located inside the general project folder, not the SRC folder. To run the program, the user can navigate to the HospitalSystem.java file, and simply press 'run' and the code should compile properly. 

Inputs are not case significant. Names and Severity levels cannot be empty when registering patients and severity level must be inputted as a number 1-5. To import a CSV file, the name of the file must be entered with '.csv' at the end. For example, 'samplePatients.csv' would be the correct way to enter the file name. 


The major data structures used were:
PriorityQueue for waiting patients (so they are ordered by severity), an ArrayList for registered patients (as they do not need to be sorted), and a LinkedList for discharged patients (to allow for dynamic sizing as the list length changes). 







