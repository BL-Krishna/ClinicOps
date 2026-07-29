package com.townclinic.clinicops;

public class ClinicApp {
    private static final int ROLE_ADMIN = 1;
    private static final int ROLE_FRONT_DESK = 2;
    private static final int ROLE_EXIT = 3;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   Welcome to TownClinic ClinicOps App   ");
        System.out.println("=========================================");

        boolean exitSystem = false;
        while (!exitSystem) {
            System.out.println("\n--- Select User Persona ---");
            System.out.println(ROLE_ADMIN + ". Clinic Administrator");
            System.out.println(ROLE_FRONT_DESK + ". Front Desk Executive");
            System.out.println(ROLE_EXIT + ". Exit Application");

            int role = ScannerHelper.readInt("Select option (1-3): ");
            switch (role) {
                case ROLE_ADMIN:
                    AdminMenu.showMenu();
                    break;
                case ROLE_FRONT_DESK:
                    FrontDeskMenu.showMenu();
                    break;
                case ROLE_EXIT:
                    System.out.println("\nThank you for using TownClinic ClinicOps. Goodbye!");
                    exitSystem = true;
                    break;
                default:
                    System.out.println("Invalid entry! Please choose a valid role option (1, 2, or 3).");
            }
        }
    }
}
