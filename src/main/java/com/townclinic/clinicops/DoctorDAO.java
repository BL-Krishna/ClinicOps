package com.townclinic.clinicops;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Doctor persistence using JPA/Hibernate.
 * Replaces raw JDBC implementation from UC16.
 */
public class DoctorDAO {

    private static final Logger logger = LogManager.getLogger(DoctorDAO.class);

    /**
     * Persists a new Doctor entity to the database.
     * Uses merge to avoid duplicate-key exceptions if the doctor already exists.
     *
     * @param doctor The Doctor to persist.
     */
    public static void insertDoctor(Doctor doctor) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(doctor);
            em.getTransaction().commit();
            logger.info("Doctor persisted to DB via JPA: " + doctor.getId() + " - " + doctor.getName());
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            logger.error("Failed to persist doctor '" + doctor.getId() + "': " + e.getMessage());
        } finally {
            em.close();
        }
    }

    /**
     * Persists a new booked slot for a doctor by merging the full entity.
     * Hibernate manages the doctor_slots collection table automatically via @ElementCollection.
     *
     * @param doctorId The doctor's ID.
     * @param slot     The slot time string.
     */
    public static void insertSlot(String doctorId, String slot) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Doctor doctor = em.find(Doctor.class, doctorId);
            if (doctor != null) {
                doctor.bookSlot(slot);
                em.merge(doctor);
                em.getTransaction().commit();
            } else {
                em.getTransaction().rollback();
                logger.warn("insertSlot: Doctor not found in DB for ID: " + doctorId);
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            logger.error("Failed to insert slot '" + slot + "' for doctor '" + doctorId + "': " + e.getMessage());
        } finally {
            em.close();
        }
    }

    /**
     * Loads all Doctor entities from the database using JPQL.
     * Booked slots are automatically loaded via @ElementCollection(fetch=EAGER).
     *
     * @return ArrayList of Doctor objects.
     */
    public static ArrayList<Doctor> loadAllDoctors() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Doctor> query = em.createQuery(
                    "SELECT d FROM Doctor d ORDER BY d.id", Doctor.class);
            List<Doctor> result = query.getResultList();
            logger.info("Loaded " + result.size() + " doctor(s) from database via JPA.");
            return new ArrayList<>(result);
        } catch (Exception e) {
            logger.error("Failed to load doctors from DB: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    /**
     * Checks if a doctor with the same name, specialization, and experience already exists.
     *
     * @return true if duplicate found, false otherwise.
     */
    public static boolean isDuplicateDoctor(String name, Specialization spec, int exp) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(d) FROM Doctor d WHERE d.name = :name " +
                            "AND d.specialization = :spec AND d.experience = :exp", Long.class)
                    .setParameter("name", name)
                    .setParameter("spec", spec)
                    .setParameter("exp", exp)
                    .getSingleResult();
            return count > 0;
        } catch (Exception e) {
            logger.error("Failed to check doctor duplicate: " + e.getMessage());
            return false;
        } finally {
            em.close();
        }
    }

    /**
     * Returns the next available doctor ID counter from the database.
     * Parses the numeric suffix from the highest existing ID (e.g. D0003 → 4).
     *
     * @return next integer counter.
     */
    public static int getNextIdCounter() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Fetch all IDs and compute the max numerically in Java to avoid DB-specific SQL
            List<String> ids = em.createQuery(
                    "SELECT d.id FROM Doctor d", String.class).getResultList();
            int max = 0;
            for (String id : ids) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
            return max + 1;
        } catch (Exception e) {
            logger.error("Failed to determine next doctor ID counter: " + e.getMessage());
            return 1;
        } finally {
            em.close();
        }
    }
}
