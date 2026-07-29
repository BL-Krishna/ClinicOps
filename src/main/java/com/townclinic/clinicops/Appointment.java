package com.townclinic.clinicops;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * JPA Entity representing a TownClinic Appointment.
 */
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "slot", length = 30, nullable = false)
    private String slot;

    /** Required by JPA — do not use directly. */
    protected Appointment() {}

    /**
     * Constructor for Appointment.
     */
    public Appointment(Patient patient, Doctor doctor, String slot) {
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public String getSlot() {
        return slot;
    }

    @Override
    public String toString() {
        return String.format("Patient: %s (%s) | Assigned Doctor: %s (%s) | Slot: %s",
                patient.getName(), patient.getId(), doctor.getName(), doctor.getId(), slot);
    }
}
