package com.townclinic.clinicops;

public class FrontDeskMenu {

    /**
     * Displays the menu options for Front Desk Executive and processes choices.
     */
    public static void showMenu() {
        boolean logout = false;
        while (!logout) {
            System.out.println("\n=== TownClinic Front Desk Menu ===");
            System.out.println("1 - Patient Registration");
            System.out.println("2 - Book Appointment");
            System.out.println("3 - Logout");

            int choice = ScannerHelper.readInt("Select option: ");
            switch (choice) {
                case 1:
                    System.out.println("[Placeholder] Future logic: Patient Registration will be implemented here.");
                    break;
                case 2:
                    System.out.println("[Placeholder] Future logic: Book Appointment will be implemented here.");
                    break;
                case 3:
                    System.out.println("Logging out from Front Desk Persona... returning to Main Menu.");
                    logout = true;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 3.");
            }
        }
    }
}
