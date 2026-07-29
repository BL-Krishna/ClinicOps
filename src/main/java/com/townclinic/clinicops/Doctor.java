package com.townclinic.clinicops;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity representing a TownClinic Doctor.
 */
@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @Column(name = "id", length = 10)
    private String id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "specialization", length = 50, nullable = false)
    private Specialization specialization;

    @Column(name = "experience", nullable = false)
    private int experience;

    @Enumerated(EnumType.STRING)
    @Column(name = "shift", length = 20, nullable = false)
    private Shift shift;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "doctor_slots", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "slot", length = 30)
    private List<String> bookedSlots = new ArrayList<>();

    /** Required by JPA — do not use directly. */
    protected Doctor() {}

    /**
     * Constructor for Doctor.
     */
    public Doctor(String id, String name, Specialization specialization, int experience, Shift shift) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.experience = experience;
        this.shift = shift;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public int getExperience() {
        return experience;
    }

    public Shift getShift() {
        return shift;
    }

    public boolean isSlotAvailable(String slot) {
        return !bookedSlots.contains(slot);
    }

    public void bookSlot(String slot) {
        bookedSlots.add(slot);
    }

    public List<String> getBookedSlots() {
        return bookedSlots;
    }

    public boolean isSlotInShift(String slot) {
        if (this.shift == Shift.BOTH) {
            return true;
        }

        // Morning slots start with 09:, 10:, 11:, 12:
        boolean isMorningSlot = slot.startsWith("09:") || slot.startsWith("10:")
                || slot.startsWith("11:") || slot.startsWith("12:");

        if (this.shift == Shift.MORNING) {
            return isMorningSlot;
        } else if (this.shift == Shift.EVENING) {
            return !isMorningSlot;
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Specialization: %s | Experience: %d years | Shift: %s",
                id, name, specialization, experience, shift);
    }
}
