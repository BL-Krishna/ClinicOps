package com.townclinic.clinicops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminMenu {

    private static final Logger logger = LogManager.getLogger(AdminMenu.class);

    private static final ArrayList<Doctor> doctorList = new ArrayList<>();
    private static int idCounter = 1;

    /**
     * Displays the menu options for Clinic Admin and processes choices.
     * Syncs doctor list from database on entry.
     */
    public static void showMenu() {
        // Sync doctors from DB into memory (avoids duplicating entries across sessions)
        syncFromDatabase();

        boolean logout = false;
        while (!logout) {
            displayAdminOptions();
            int choice = ScannerHelper.readInt("Select option: ");
            switch (choice) {
                case 1:
                    registerDoctors();
                    break;
                case 2:
                    importDoctorsFromCSV();
                    break;
                case 3:
                    viewAuditLogs();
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
     * Loads all doctors from DB into memory and calibrates the ID counter.
     * Clears the in-memory list first to avoid stale duplicates.
     */
    private static void syncFromDatabase() {
        try {
            ArrayList<Doctor> fromDb = DoctorDAO.loadAllDoctors();
            doctorList.clear();
            doctorList.addAll(fromDb);
            idCounter = DoctorDAO.getNextIdCounter();
            logger.info("Admin: synced " + doctorList.size() + " doctor(s) from DB. Next ID counter: " + idCounter);
        } catch (Exception e) {
            logger.warn("Admin: DB sync skipped (DB may be unavailable): " + e.getMessage());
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
     * Prompt and register details of 3 doctors using the Doctor class, ArrayList, and Enums.
     * Validates that experience is between 0 and 60 years.
     */
    private static void registerDoctors() {
        System.out.println("\n--- Register 3 Doctors ---");
        for (int i = 1; i <= 3; i++) {
            System.out.println("\nEnter details for Doctor " + i + ":");
            String name = ScannerHelper.readString("Enter Name: ");

            // Specialization Enum Choice selection
            Specialization spec = ScannerHelper.readEnumChoice("Select Specialization:", Specialization.class);

            // Experience with boundary validation (0–60 years)
            int exp;
            while (true) {
                exp = ScannerHelper.readInt("Enter Experience (in years): ");
                if (exp >= 0 && exp <= 60) {
                    break;
                }
                System.out.println("Invalid experience! Please enter a value between 0 and 60 years.");
                logger.warn(
                        "Validation failed: Doctor experience value '" + exp
                        + "' is out of acceptable range (0-60). Re-prompting.");
            }

            // Shift Enum Choice selection
            Shift shift = ScannerHelper.readEnumChoice("Select Availability Shift:", Shift.class);

            // Auto-generate Unique Padded ID
            String id = String.format("D%04d", idCounter++);
            Doctor doctor = new Doctor(id, name, spec, exp, shift);
            doctorList.add(doctor);
            // Persist to database
            DoctorDAO.insertDoctor(doctor);
        }
        System.out.println("\nAll 3 doctors registered successfully!");
    }

    /**
     * Displays details of registered doctors using their toString() method.
     */
    private static void displayDoctors() {
        System.out.println("\n--- Registered Doctors List ---");
        if (doctorList.isEmpty()) {
            System.out.println("No doctors registered in the system yet.");
            return;
        }
        for (Doctor doc : doctorList) {
            System.out.println(doc);
        }
    }

    /**
     * Imports doctor records from a CSV file using OpenCSV.
     * Persists each successfully imported doctor to the database.
     */
    private static void importDoctorsFromCSV() {
        String filePath = ScannerHelper.readString("Enter CSV file path: ");
        try {
            java.util.List<Doctor> imported = FileHandler.readDoctorsWithOpenCSV(filePath, doctorList, idCounter);
            doctorList.addAll(imported);
            idCounter += imported.size();
            // Persist each newly imported doctor to DB
            for (Doctor doc : imported) {
                DoctorDAO.insertDoctor(doc);
            }
            System.out.println("\nSuccessfully processed CSV file. Imported " + imported.size() + " new doctors!");
        } catch (java.io.IOException e) {
            System.out.println("Error reading the file: " + e.getMessage());
        }
    }

    /**
     * Expose doctor list for future use cases (like FrontDesk scheduling).
     *
     * @return The list of registered doctors.
     */
    public static ArrayList<Doctor> getDoctorList() {
        return doctorList;
    }

    /**
     * Reads and prints the system audit logs directly from the log file.
     */
    private static void viewAuditLogs() {
        System.out.println("\n--- System Audit Logs ---");
        File logFile = new File("log/audit.log");
        if (!logFile.exists()) {
            System.out.println("No logs recorded yet.");
            return;
        }
        try {
            List<String> logs = Files.readAllLines(Paths.get("log/audit.log"));
            if (logs.isEmpty()) {
                System.out.println("No logs recorded yet.");
                return;
            }
            for (String log : logs) {
                System.out.println(log);
            }
        } catch (IOException e) {
            System.err.println("Failed to read audit log file: " + e.getMessage());
            logger.error("Failed to read audit log: " + e.getMessage());
        }
    }
}
