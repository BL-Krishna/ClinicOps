package com.townclinic.clinicops;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Singleton factory for JPA EntityManager instances.
 * Wraps the Hibernate EntityManagerFactory lifecycle.
 */
public class JPAUtil {

    private static final Logger logger = LogManager.getLogger(JPAUtil.class);
    private static final String PERSISTENCE_UNIT = "clinicops-pu";

    private static EntityManagerFactory emf;

    /**
     * Initializes the EntityManagerFactory if not already done.
     */
    private static synchronized void init() {
        if (emf == null || !emf.isOpen()) {
            try {
                emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
                logger.info("JPA EntityManagerFactory initialized for persistence unit: " + PERSISTENCE_UNIT);
            } catch (Exception e) {
                logger.error("Failed to initialize JPA EntityManagerFactory: " + e.getMessage());
                throw new RuntimeException(
                        "Could not initialize Hibernate. Ensure MySQL is running and persistence.xml is correct.", e);
            }
        }
    }

    /**
     * Returns a new EntityManager from the factory.
     * Callers are responsible for closing it after use.
     *
     * @return a fresh EntityManager.
     */
    public static EntityManager getEntityManager() {
        init();
        return emf.createEntityManager();
    }

    /**
     * Closes the EntityManagerFactory gracefully (call on application exit).
     */
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            logger.info("JPA EntityManagerFactory closed.");
        }
    }
}
