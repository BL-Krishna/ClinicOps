package com.townclinic.clinicops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for Patient persistence.
 * Handles INSERT, SELECT, and mobile-number lookup operations.
 */
public class PatientDAO {

    private static final Logger logger = LogManager.getLogger(PatientDAO.class);

    /**
     * Inserts a Patient record into the database.
     *
     * @param patient The Patient to persist.
     */
    public static void insertPatient(Patient patient) {
        String sql = "INSERT IGNORE INTO patients (id, name, gender, age, mobile) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, patient.getId());
                ps.setString(2, patient.getName());
                ps.setString(3, patient.getGender());
                ps.setInt(4, patient.getAge());
                ps.setString(5, patient.getMobileNumber());
                ps.executeUpdate();
                logger.info("Patient persisted to DB: " + patient.getId() + " - " + patient.getName());
            }
        } catch (SQLException e) {
            logger.error("Failed to insert patient '" + patient.getId() + "': " + e.getMessage());
        }
    }

    /**
     * Loads all patients from the database.
     *
     * @return ArrayList of Patient objects populated from DB.
     */
    public static ArrayList<Patient> loadAllPatients() {
        ArrayList<Patient> patients = new ArrayList<>();
        String sql = "SELECT id, name, gender, age, mobile FROM patients ORDER BY id";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id     = rs.getString("id");
                    String name   = rs.getString("name");
                    String gender = rs.getString("gender");
                    int    age    = rs.getInt("age");
                    String mobile = rs.getString("mobile");
                    patients.add(new Patient(id, name, gender, age, mobile));
                }
            }
            logger.info("Loaded " + patients.size() + " patient(s) from database.");
        } catch (SQLException e) {
            logger.error("Failed to load patients from DB: " + e.getMessage());
        }
        return patients;
    }

    /**
     * Finds a patient by mobile number from the database.
     *
     * @param mobile The mobile number to search.
     * @return Patient if found, null otherwise.
     */
    public static Patient findByMobile(String mobile) {
        String sql = "SELECT id, name, gender, age, mobile FROM patients WHERE mobile = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, mobile);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Patient(
                                rs.getString("id"),
                                rs.getString("name"),
                                rs.getString("gender"),
                                rs.getInt("age"),
                                rs.getString("mobile")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to find patient by mobile '" + mobile + "': " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns the next available patient ID counter from the database.
     *
     * @return next integer (e.g. 3 if P0002 is the last patient ID).
     */
    public static int getNextIdCounter() {
        String sql = "SELECT MAX(CAST(SUBSTRING(id, 2) AS UNSIGNED)) FROM patients";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject(1) != null) {
                    return rs.getInt(1) + 1;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to determine next patient ID counter: " + e.getMessage());
        }
        return 1;
    }
}
