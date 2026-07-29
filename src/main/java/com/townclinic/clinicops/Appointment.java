package com.townclinic.clinicops;

public class Appointment {
    private final Patient patient;
    private final Doctor doctor;
    private final String slot;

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
