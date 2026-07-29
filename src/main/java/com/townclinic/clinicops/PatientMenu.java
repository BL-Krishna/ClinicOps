package com.townclinic.clinicops;

import java.util.ArrayList;

public class PatientMenu {

    /**
     * Entry point for Patient persona menu loop.
     */
    public static void showMenu() {
        boolean logout = false;
        while (!logout) {
            System.out.println("\n=== TownClinic Patient Menu ===");
            System.out.println("1 - View Doctor List (Specializations & Availability)");
            System.out.println("2 - Logout");

            int choice = ScannerHelper.readInt("Select option: ");
            switch (choice) {
                case 1:
                    viewDoctors();
                    break;
                case 2:
                    System.out.println("Logging out from Patient Persona... returning to Main Menu.");
                    logout = true;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 2.");
            }
        }
    }

    /**
     * Prints details of doctor specializations and their availability shifts.
     */
    private static void viewDoctors() {
        System.out.println("\n--- Registered Doctors & Specializations ---");
        ArrayList<Doctor> doctors = AdminMenu.getDoctorList();
        if (doctors.isEmpty()) {
            System.out.println("No doctors registered in the clinic yet.");
            return;
        }
        for (Doctor doc : doctors) {
            System.out.printf("Name: %s | Specialization: %s | Shift: %s\n",
                    doc.getName(), doc.getSpecialization(), doc.getShift());
        }
    }
}
