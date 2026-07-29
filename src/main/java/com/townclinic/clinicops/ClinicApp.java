package com.townclinic.clinicops;

public class ClinicApp {
    private static final int ROLE_ADMIN = 1;
    private static final int ROLE_FRONT_DESK = 2;
    private static final int ROLE_DOCTOR = 3;
    private static final int ROLE_PATIENT = 4;
    private static final int ROLE_EXIT = 5;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   Welcome to TownClinic ClinicOps App   ");
        System.out.println("=========================================");

        boolean exitSystem = false;
        while (!exitSystem) {
            System.out.println("\n--- Select User Persona ---");
            System.out.println(ROLE_ADMIN + ". Clinic Administrator");
            System.out.println(ROLE_FRONT_DESK + ". Front Desk Executive");
            System.out.println(ROLE_DOCTOR + ". Doctor");
            System.out.println(ROLE_PATIENT + ". Patient");
            System.out.println(ROLE_EXIT + ". Exit Application");

            int role = ScannerHelper.readInt("Select option (1-5): ");
            switch (role) {
                case ROLE_ADMIN:
                    AdminMenu.showMenu();
                    break;
                case ROLE_FRONT_DESK:
                    FrontDeskMenu.showMenu();
                    break;
                case ROLE_DOCTOR:
                    DoctorMenu.showMenu();
                    break;
                case ROLE_PATIENT:
                    PatientMenu.showMenu();
                    break;
                case ROLE_EXIT:
                    System.out.println("\nThank you for using TownClinic ClinicOps. Goodbye!");
                    JPAUtil.close();
                    exitSystem = true;
                    break;
                default:
                    System.out.println("Invalid entry! Please choose a valid role option (1-5).");
            }
        }
    }
}
