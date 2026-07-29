package com.townclinic.clinicops;

import java.util.ArrayList;

public class FrontDeskMenu {

    private static final ArrayList<Patient> patientList = new ArrayList<>();
    private static int patientIdCounter = 1;

    /**
     * Displays the menu options for Front Desk Executive and processes choices.
     */
    public static void showMenu() {
        boolean logout = false;
        while (!logout) {
            displayFrontDeskOptions();
            int choice = ScannerHelper.readInt("Select option: ");
            switch (choice) {
                case 1:
                    registerPatient();
                    break;
                case 2:
                    viewPatients();
                    break;
                case 3:
                    System.out.println("[Placeholder] Future logic: Book Appointment will be implemented here.");
                    break;
                case 4:
                    System.out.println("Logging out from Front Desk Persona... returning to Main Menu.");
                    logout = true;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 4.");
            }
        }
    }

    /**
     * Displays Front Desk options.
     */
    private static void displayFrontDeskOptions() {
        System.out.println("\n=== TownClinic Front Desk Menu ===");
        System.out.println("1 - Patient Registration");
        System.out.println("2 - View Patients List");
        System.out.println("3 - Book Appointment");
        System.out.println("4 - Logout");
    }

    /**
     * Registers a new patient.
     */
    private static void registerPatient() {
        System.out.println("\n--- Patient Registration ---");
        String name = ScannerHelper.readString("Enter Patient Name: ");
        String gender = ScannerHelper.readString("Enter Gender: ");
        int age = ScannerHelper.readInt("Enter Age: ");
        String mobile = ScannerHelper.readMobileNumber("Enter Mobile Number: ");

        // Auto-generate Unique Patient ID
        String id = String.format("P%04d", patientIdCounter++);
        Patient patient = new Patient(id, name, gender, age, mobile);
        patientList.add(patient);

        System.out.println("\nPatient registered successfully! Generated ID: " + id);
    }

    /**
     * Displays list of all registered patients.
     */
    private static void viewPatients() {
        System.out.println("\n--- Registered Patients List ---");
        if (patientList.isEmpty()) {
            System.out.println("No patients registered in the system yet.");
            return;
        }
        for (Patient p : patientList) {
            System.out.println(p);
        }
    }

    /**
     * Expose patientList for future use cases.
     *
     * @return The list of registered patients.
     */
    public static ArrayList<Patient> getPatientList() {
        return patientList;
    }
}
