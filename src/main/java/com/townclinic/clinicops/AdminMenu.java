package com.townclinic.clinicops;

public class AdminMenu {

    /**
     * Displays the menu options for Clinic Admin and processes choices.
     */
    public static void showMenu() {
        boolean logout = false;
        while (!logout) {
            System.out.println("\n=== TownClinic Admin Menu ===");
            System.out.println("1 - Doctor's Data entry");
            System.out.println("2 - Bulk Data Entry (from .csv file)");
            System.out.println("3 - View Audit Logs");
            System.out.println("4 - Logout");

            int choice = ScannerHelper.readInt("Select option: ");
            switch (choice) {
                case 1:
                    System.out.println("[Placeholder] Future logic: Doctor's Data entry will be implemented here.");
                    break;
                case 2:
                    System.out.println("[Placeholder] Future logic: Bulk Data Entry from .csv will be implemented here.");
                    break;
                case 3:
                    System.out.println("[Placeholder] Future logic: View Audit Logs will be implemented here.");
                    break;
                case 4:
                    System.out.println("Logging out from Admin Persona... returning to Main Menu.");
                    logout = true;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 4.");
            }
        }
    }
}
