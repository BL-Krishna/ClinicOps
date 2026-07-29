package com.townclinic.clinicops;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Appointment persistence using JPA/Hibernate.
 * Replaces raw JDBC implementation from UC16.
 */
public class AppointmentDAO {

    private static final Logger logger = LogManager.getLogger(AppointmentDAO.class);

    /**
     * Persists a new Appointment entity to the database.
     * The associated Patient and Doctor must already exist in the DB (managed entities).
     *
     * @param appointment The Appointment to persist.
     */
    public static void insertAppointment(Appointment appointment) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            // Re-attach the Patient and Doctor references to the current EntityManager
            Patient managedPatient = em.find(Patient.class, appointment.getPatient().getId());
            Doctor  managedDoctor  = em.find(Doctor.class,  appointment.getDoctor().getId());

            if (managedPatient == null || managedDoctor == null) {
                em.getTransaction().rollback();
                logger.error("insertAppointment: Patient or Doctor not found in DB. Appointment not persisted.");
                return;
            }

            Appointment managed = new Appointment(managedPatient, managedDoctor, appointment.getSlot());
            em.persist(managed);
            em.getTransaction().commit();
            logger.info("Appointment persisted to DB via JPA: Patient=" + managedPatient.getId()
                    + " Doctor=" + managedDoctor.getId()
                    + " Slot=" + appointment.getSlot());
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            logger.error("Failed to persist appointment: " + e.getMessage());
        } finally {
            em.close();
        }
    }

    /**
     * Loads all Appointment entities from the database using JPQL.
     * Hibernate automatically resolves the @ManyToOne patient and doctor references.
     * The doctors/patients parameters are accepted for API compatibility but not used.
     *
     * @param doctors  Unused — kept for API compatibility with UC16 signature.
     * @param patients Unused — kept for API compatibility with UC16 signature.
     * @return ArrayList of Appointment objects with fully resolved Patient and Doctor.
     */
    public static ArrayList<Appointment> loadAllAppointments(
            ArrayList<Doctor> doctors, ArrayList<Patient> patients) {

        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Appointment> query = em.createQuery(
                    "SELECT a FROM Appointment a ORDER BY a.id", Appointment.class);
            List<Appointment> result = query.getResultList();
            logger.info("Loaded " + result.size() + " appointment(s) from database via JPA.");
            return new ArrayList<>(result);
        } catch (Exception e) {
            logger.error("Failed to load appointments from DB: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }
}
