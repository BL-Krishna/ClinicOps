package com.townclinic.clinicops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for Appointment persistence.
 * Handles INSERT and SELECT operations against the appointments table.
 */
public class AppointmentDAO {

    private static final Logger logger = LogManager.getLogger(AppointmentDAO.class);

    /**
     * Inserts an Appointment record into the database.
     *
     * @param appointment The Appointment to persist.
     */
    public static void insertAppointment(Appointment appointment) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, slot) VALUES (?, ?, ?)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, appointment.getPatient().getId());
                ps.setString(2, appointment.getDoctor().getId());
                ps.setString(3, appointment.getSlot());
                ps.executeUpdate();
                logger.info("Appointment persisted to DB: Patient=" + appointment.getPatient().getId()
                        + " Doctor=" + appointment.getDoctor().getId()
                        + " Slot=" + appointment.getSlot());
            }
        } catch (SQLException e) {
            logger.error("Failed to insert appointment: " + e.getMessage());
        }
    }

    /**
     * Loads all appointments from the database, reconstructing Appointment objects
     * by matching patient_id and doctor_id against the provided in-memory lists.
     *
     * @param doctors  The in-memory list of loaded doctors (already populated).
     * @param patients The in-memory list of loaded patients (already populated).
     * @return ArrayList of Appointment objects.
     */
    public static ArrayList<Appointment> loadAllAppointments(
            ArrayList<Doctor> doctors, ArrayList<Patient> patients) {

        ArrayList<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT patient_id, doctor_id, slot FROM appointments ORDER BY id";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String patientId = rs.getString("patient_id");
                    String doctorId  = rs.getString("doctor_id");
                    String slot      = rs.getString("slot");

                    Patient patient = findPatientById(patients, patientId);
                    Doctor  doctor  = findDoctorById(doctors, doctorId);

                    if (patient != null && doctor != null) {
                        appointments.add(new Appointment(patient, doctor, slot));
                    } else {
                        logger.warn("Skipping appointment with unresolved patient_id='" + patientId
                                + "' or doctor_id='" + doctorId + "'.");
                    }
                }
            }
            logger.info("Loaded " + appointments.size() + " appointment(s) from database.");
        } catch (SQLException e) {
            logger.error("Failed to load appointments from DB: " + e.getMessage());
        }
        return appointments;
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private static Patient findPatientById(ArrayList<Patient> patients, String id) {
        for (Patient p : patients) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    private static Doctor findDoctorById(ArrayList<Doctor> doctors, String id) {
        for (Doctor d : doctors) {
            if (d.getId().equals(id)) return d;
        }
        return null;
    }
}
