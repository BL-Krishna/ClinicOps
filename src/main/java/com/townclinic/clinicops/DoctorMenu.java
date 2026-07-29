package com.townclinic.clinicops;

public class DoctorMenu {

    /**
     * Entry point for Doctor persona. Verifies Doctor ID and displays their options.
     */
    public static void showMenu() {
        System.out.println("\n--- Doctor Persona Verification ---");
        String id = ScannerHelper.readString("Enter Doctor ID: ").trim();

        Doctor doctor = findDoctorById(id);
        if (doctor == null) {
            System.out.println("Doctor not found! Access denied.");
            LogManager.getInstance().warn("Doctor login failed: ID '" + id + "' not found.");
            return;
        }

        LogManager.getInstance().info("Doctor '" + doctor.getName() + "' (ID: " + id + ") logged in successfully.");

        boolean logout = false;
        while (!logout) {
            System.out.println("\n=== TownClinic Doctor Menu ===");
            System.out.println("1 - View My Profile");
            System.out.println("2 - Logout");

            int choice = ScannerHelper.readInt("Select option: ");
            switch (choice) {
                case 1:
                    viewProfile(doctor);
                    break;
                case 2:
                    System.out.println("Logging out from Doctor Persona... returning to Main Menu.");
                    logout = true;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 2.");
            }
        }
    }

    /**
     * Search doctor by ID in the global doctor registry.
     */
    private static Doctor findDoctorById(String id) {
        for (Doctor doc : AdminMenu.getDoctorList()) {
            if (doc.getId().equalsIgnoreCase(id)) {
                return doc;
            }
        }
        return null;
    }

    /**
     * Displays complete profile details for a doctor.
     */
    private static void viewProfile(Doctor doc) {
        System.out.println("\n--- Doctor Profile Details ---");
        System.out.println("Doctor ID       : " + doc.getId());
        System.out.println("Name            : " + doc.getName());
        System.out.println("Specialization  : " + doc.getSpecialization());
        System.out.println("Experience      : " + doc.getExperience() + " years");
        System.out.println("Shift Available : " + doc.getShift());
        
        System.out.print("Booked Slots    : ");
        if (doc.getBookedSlots().isEmpty()) {
            System.out.println("No slots booked yet.");
        } else {
            System.out.println(String.join(", ", doc.getBookedSlots()));
        }
    }
}
