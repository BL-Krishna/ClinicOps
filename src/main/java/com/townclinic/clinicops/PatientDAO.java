package com.townclinic.clinicops;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Patient persistence using JPA/Hibernate.
 * Replaces raw JDBC implementation from UC16.
 */
public class PatientDAO {

    private static final Logger logger = LogManager.getLogger(PatientDAO.class);

    /**
     * Persists a new Patient entity to the database.
     *
     * @param patient The Patient to persist.
     */
    public static void insertPatient(Patient patient) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(patient);
            em.getTransaction().commit();
            logger.info("Patient persisted to DB via JPA: " + patient.getId() + " - " + patient.getName());
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            logger.error("Failed to persist patient '" + patient.getId() + "': " + e.getMessage());
        } finally {
            em.close();
        }
    }

    /**
     * Loads all Patient entities from the database using JPQL.
     *
     * @return ArrayList of Patient objects.
     */
    public static ArrayList<Patient> loadAllPatients() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Patient> query = em.createQuery(
                    "SELECT p FROM Patient p ORDER BY p.id", Patient.class);
            List<Patient> result = query.getResultList();
            logger.info("Loaded " + result.size() + " patient(s) from database via JPA.");
            return new ArrayList<>(result);
        } catch (Exception e) {
            logger.error("Failed to load patients from DB: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    /**
     * Finds a Patient by mobile number using a JPQL query.
     *
     * @param mobile The mobile number to search.
     * @return Patient if found, null otherwise.
     */
    public static Patient findByMobile(String mobile) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Patient p WHERE p.mobileNumber = :mobile", Patient.class)
                    .setParameter("mobile", mobile)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            logger.error("Failed to find patient by mobile '" + mobile + "': " + e.getMessage());
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Returns the next available patient ID counter from the database.
     *
     * @return next integer counter.
     */
    public static int getNextIdCounter() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<String> ids = em.createQuery(
                    "SELECT p.id FROM Patient p", String.class).getResultList();
            int max = 0;
            for (String id : ids) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
            return max + 1;
        } catch (Exception e) {
            logger.error("Failed to determine next patient ID counter: " + e.getMessage());
            return 1;
        } finally {
            em.close();
        }
    }
}
