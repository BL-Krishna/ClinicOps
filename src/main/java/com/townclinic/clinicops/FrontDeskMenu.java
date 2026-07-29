package com.townclinic.clinicops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class FrontDeskMenu {

    private static final Logger logger = LogManager.getLogger(FrontDeskMenu.class);

    private static final ArrayList<Patient> patientList = new ArrayList<>();
    private static final ArrayList<Appointment> appointmentList = new ArrayList<>();
    private static int patientIdCounter = 1;

    /**
     * Displays the menu options for Front Desk Executive and processes choices.
     * Syncs patient and appointment data from DB on entry.
     */
    public static void showMenu() {
        // Sync patients and appointments from DB into memory
        syncFromDatabase();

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
                    bookAppointment();
                    break;
                case 4:
                    viewAppointments();
                    break;
                case 5:
                    System.out.println("Logging out from Front Desk Persona... returning to Main Menu.");
                    logout = true;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 5.");
            }
        }
    }

    /**
     * Syncs patients and appointments from the database into in-memory lists.
     * Clears existing in-memory data first to avoid duplication.
     */
    private static void syncFromDatabase() {
        try {
            ArrayList<Patient> fromDbPatients = PatientDAO.loadAllPatients();
            patientList.clear();
            patientList.addAll(fromDbPatients);
            patientIdCounter = PatientDAO.getNextIdCounter();

            ArrayList<Appointment> fromDbAppts = AppointmentDAO.loadAllAppointments(
                    AdminMenu.getDoctorList(), patientList);
            appointmentList.clear();
            appointmentList.addAll(fromDbAppts);

            logger.info("FrontDesk: synced " + patientList.size() + " patient(s) and "
                    + appointmentList.size() + " appointment(s) from DB.");
        } catch (Exception e) {
            logger.warn("FrontDesk: DB sync skipped (DB may be unavailable): " + e.getMessage());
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
        System.out.println("4 - View Appointments List");
        System.out.println("5 - Logout");
    }

    /**
     * Registers a new patient.
     */
    private static void registerPatient() {
        System.out.println("\n--- Patient Registration ---");
        String mobile = ScannerHelper.readMobileNumber("Enter Mobile Number: ");

        // Check if patient already registered
        Patient existingPatient = findPatientByMobile(mobile);
        if (existingPatient != null) {
            System.out.println("\nWelcome back, " + existingPatient.getName() + "!");
            System.out.println("Patient already exists with details: " + existingPatient);
            logger.warn("Registration aborted: Patient with mobile " + mobile + " is already registered (ID: " + existingPatient.getId() + ").");
            return;
        }

        String name = ScannerHelper.readString("Enter Patient Name: ");
        String gender = ScannerHelper.readString("Enter Gender: ");

        // Age with boundary validation (0–120 years)
        int age;
        while (true) {
            age = ScannerHelper.readInt("Enter Age: ");
            if (age >= 0 && age <= 120) {
                break;
            }
            System.out.println("Invalid age! Please enter a value between 0 and 120.");
            logger.warn(
                    "Validation failed: Patient age value '" + age
                    + "' is out of acceptable range (0-120). Re-prompting.");
        }

        // Auto-generate Unique Patient ID
        String id = String.format("P%04d", patientIdCounter++);
        Patient patient = new Patient(id, name, gender, age, mobile);
        patientList.add(patient);

        System.out.println("\nPatient registered successfully! Generated ID: " + id);
        logger.info("Registered Patient: Name: " + name + ", ID: " + id + ", Mobile: " + mobile);
        // Persist to database
        PatientDAO.insertPatient(patient);
    }

    /**
     * Helper method to search patient by mobile number.
     *
     * @param mobile Mobile number to search.
     * @return The patient if found, null otherwise.
     */
    private static Patient findPatientByMobile(String mobile) {
        for (Patient p : patientList) {
            if (p.getMobileNumber().equals(mobile)) {
                return p;
            }
        }
        return null;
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
     * Books an appointment for a registered patient based on specialization and slot availability.
     */
    private static void bookAppointment() {
        System.out.println("\n--- Book Appointment ---");
        String mobile = ScannerHelper.readMobileNumber("Enter Patient Mobile Number: ");
        Patient patient = findPatientByMobile(mobile);
        if (patient == null) {
            System.out.println("Patient not registered! Please register the patient first.");
            logger.warn("Appointment booking failed: Patient mobile " + mobile + " is not registered.");
            return;
        }

        // Prompt for specialization
        Specialization requestedSpec = ScannerHelper.readEnumChoice("Select Specialization Looking For:", Specialization.class);

        String slot = ScannerHelper.selectSlot();

        // Get list of doctors registered
        ArrayList<Doctor> allDoctors = AdminMenu.getDoctorList();
        if (allDoctors.isEmpty()) {
            System.out.println("No doctors are registered in the system yet. Please contact the administrator.");
            logger.error("Appointment booking failed: No doctors are registered in the system.");
            return;
        }

        // Use Stream API to find the first doctor matching specialization, shift compatibility, and availability
        java.util.Optional<Doctor> assignedDocOpt = allDoctors.stream()
                .filter(doc -> doc.getSpecialization() == requestedSpec)
                .filter(doc -> doc.isSlotInShift(slot))
                .filter(doc -> doc.isSlotAvailable(slot))
                .findFirst();

        if (assignedDocOpt.isEmpty()) {
            System.out.println("No doctors are available for " + requestedSpec + " in the selected slot (" + slot + ").");
            logger.warn("Appointment booking failed: No available doctor found for Specialization: " + requestedSpec + ", Slot: " + slot);
            return;
        }

        Doctor assignedDoc = assignedDocOpt.get();

        // Block the slot for the doctor
        assignedDoc.bookSlot(slot);

        // Record the appointment
        Appointment appt = new Appointment(patient, assignedDoc, slot);
        appointmentList.add(appt);

        System.out.println("\nAppointment successfully booked!");
        System.out.println(appt);
        logger.info("Appointment Booked: " + appt);
        // Persist slot booking and appointment to database
        DoctorDAO.insertSlot(assignedDoc.getId(), slot);
        AppointmentDAO.insertAppointment(appt);
    }

    /**
     * Displays list of all booked appointments.
     */
    private static void viewAppointments() {
        System.out.println("\n--- Booked Appointments List ---");
        if (appointmentList.isEmpty()) {
            System.out.println("No appointments booked in the system yet.");
            return;
        }
        for (Appointment appt : appointmentList) {
            System.out.println(appt);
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
