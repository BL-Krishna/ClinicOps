package com.townclinic.clinicops;

public class AdminMenu {

    // Doctor 1 variables
    private static String doc1Name;
    private static String doc1Specialization;
    private static int doc1Experience = -1;

    // Doctor 2 variables
    private static String doc2Name;
    private static String doc2Specialization;
    private static int doc2Experience = -1;

    // Doctor 3 variables
    private static String doc3Name;
    private static String doc3Specialization;
    private static int doc3Experience = -1;

    /**
     * Displays the menu options for Clinic Admin and processes choices.
     */
    public static void showMenu() {
        boolean logout = false;
        while (!logout) {
            displayAdminOptions();
            int choice = ScannerHelper.readInt("Select option: ");
            switch (choice) {
                case 1:
                    registerDoctors();
                    break;
                case 2:
                    System.out.println("[Placeholder] Future logic: Bulk Data Entry from .csv will be implemented here.");
                    break;
                case 3:
                    System.out.println("[Placeholder] Future logic: View Audit Logs will be implemented here.");
                    break;
                case 4:
                    displayDoctors();
                    break;
                case 5:
                    System.out.println("Logging out from Admin Persona... returning to Main Menu.");
                    logout = true;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 5.");
            }
        }
    }

    /**
     * Displays the Admin Menu options.
     */
    private static void displayAdminOptions() {
        System.out.println("\n=== TownClinic Admin Menu ===");
        System.out.println("1 - Doctor's Data entry");
        System.out.println("2 - Bulk Data Entry (from .csv file)");
        System.out.println("3 - View Audit Logs");
        System.out.println("4 - View Doctor's List");
        System.out.println("5 - Logout");
    }

    /**
     * Prompt and register details of 3 doctors.
     */
    private static void registerDoctors() {
        System.out.println("\n--- Register 3 Doctors ---");
        for (int i = 1; i <= 3; i++) {
            System.out.println("\nEnter details for Doctor " + i + ":");
            String name = ScannerHelper.readString("Enter Name: ");
            String spec = ScannerHelper.readString("Enter Specialization: ");
            int exp = ScannerHelper.readInt("Enter Experience (in years): ");
            storeDoctorData(i, name, spec, exp);
        }
        System.out.println("\nAll 3 doctors registered successfully!");
    }

    /**
     * Stores doctor details into corresponding class-level variables using parameters.
     */
    private static void storeDoctorData(int doctorNum, String name, String specialization, int experience) {
        if (doctorNum == 1) {
            doc1Name = name;
            doc1Specialization = specialization;
            doc1Experience = experience;
        } else if (doctorNum == 2) {
            doc2Name = name;
            doc2Specialization = specialization;
            doc2Experience = experience;
        } else if (doctorNum == 3) {
            doc3Name = name;
            doc3Specialization = specialization;
            doc3Experience = experience;
        }
    }

    /**
     * Displays details of registered doctors.
     */
    private static void displayDoctors() {
        System.out.println("\n--- Registered Doctors List ---");
        
        if (doc1Experience != -1) {
            System.out.println("Doctor 1 -> Name: " + doc1Name + ", Specialization: " + doc1Specialization + ", Experience: " + doc1Experience + " years");
        } else {
            System.out.println("Doctor 1: Not Registered");
        }

        if (doc2Experience != -1) {
            System.out.println("Doctor 2 -> Name: " + doc2Name + ", Specialization: " + doc2Specialization + ", Experience: " + doc2Experience + " years");
        } else {
            System.out.println("Doctor 2: Not Registered");
        }

        if (doc3Experience != -1) {
            System.out.println("Doctor 3 -> Name: " + doc3Name + ", Specialization: " + doc3Specialization + ", Experience: " + doc3Experience + " years");
        } else {
            System.out.println("Doctor 3: Not Registered");
        }
    }
}
