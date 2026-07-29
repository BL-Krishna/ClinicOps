package com.townclinic.clinicops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Doctor persistence.
 * Handles INSERT and SELECT operations against the doctors and doctor_slots tables.
 */
public class DoctorDAO {

    private static final Logger logger = LogManager.getLogger(DoctorDAO.class);

    /**
     * Inserts a Doctor record (and its already-booked slots) into the database.
     *
     * @param doctor The Doctor to persist.
     */
    public static void insertDoctor(Doctor doctor) {
        String sql = "INSERT IGNORE INTO doctors (id, name, specialization, experience, shift) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, doctor.getId());
                ps.setString(2, doctor.getName());
                ps.setString(3, doctor.getSpecialization().name());
                ps.setInt(4, doctor.getExperience());
                ps.setString(5, doctor.getShift().name());
                ps.executeUpdate();
                logger.info("Doctor persisted to DB: " + doctor.getId() + " - " + doctor.getName());
            }
            // Persist any slots already booked (e.g. when loading from CSV and re-inserting)
            for (String slot : doctor.getBookedSlots()) {
                insertSlot(doctor.getId(), slot);
            }
        } catch (SQLException e) {
            logger.error("Failed to insert doctor '" + doctor.getId() + "': " + e.getMessage());
        }
    }

    /**
     * Inserts a booked slot for a given doctor into the doctor_slots table.
     *
     * @param doctorId The doctor's ID.
     * @param slot     The slot time string.
     */
    public static void insertSlot(String doctorId, String slot) {
        String sql = "INSERT INTO doctor_slots (doctor_id, slot) VALUES (?, ?)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, doctorId);
                ps.setString(2, slot);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            logger.error("Failed to insert slot '" + slot + "' for doctor '" + doctorId + "': " + e.getMessage());
        }
    }

    /**
     * Loads all doctors from the database, including their booked slots.
     *
     * @return ArrayList of Doctor objects populated from DB.
     */
    public static ArrayList<Doctor> loadAllDoctors() {
        ArrayList<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT id, name, specialization, experience, shift FROM doctors ORDER BY id";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id   = rs.getString("id");
                    String name = rs.getString("name");
                    String specStr  = rs.getString("specialization");
                    int    exp  = rs.getInt("experience");
                    String shiftStr = rs.getString("shift");

                    Specialization spec  = Specialization.valueOf(specStr);
                    Shift          shift = Shift.valueOf(shiftStr);

                    Doctor doctor = new Doctor(id, name, spec, exp, shift);

                    // Load booked slots for this doctor
                    List<String> slots = loadSlotsForDoctor(conn, id);
                    for (String slot : slots) {
                        doctor.bookSlot(slot);
                    }
                    doctors.add(doctor);
                }
            }
            logger.info("Loaded " + doctors.size() + " doctor(s) from database.");
        } catch (SQLException e) {
            logger.error("Failed to load doctors from DB: " + e.getMessage());
        }
        return doctors;
    }

    /**
     * Loads all booked slots for a given doctor from the doctor_slots table.
     */
    private static List<String> loadSlotsForDoctor(Connection conn, String doctorId) throws SQLException {
        List<String> slots = new ArrayList<>();
        String sql = "SELECT slot FROM doctor_slots WHERE doctor_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    slots.add(rs.getString("slot"));
                }
            }
        }
        return slots;
    }

    /**
     * Checks if a doctor with the same name, specialization, and experience already exists in DB.
     *
     * @return true if duplicate found, false otherwise.
     */
    public static boolean isDuplicateDoctor(String name, Specialization spec, int exp) {
        String sql = "SELECT COUNT(*) FROM doctors WHERE name = ? AND specialization = ? AND experience = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, spec.name());
                ps.setInt(3, exp);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to check doctor duplicate: " + e.getMessage());
        }
        return false;
    }

    /**
     * Returns the highest numeric suffix of all doctor IDs in the DB,
     * so the in-memory ID counter can be initialized correctly on startup.
     *
     * @return next available integer counter (e.g. 4 if D0003 is the last ID).
     */
    public static int getNextIdCounter() {
        String sql = "SELECT MAX(CAST(SUBSTRING(id, 2) AS UNSIGNED)) FROM doctors";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject(1) != null) {
                    return rs.getInt(1) + 1;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to determine next doctor ID counter: " + e.getMessage());
        }
        return 1;
    }
}
