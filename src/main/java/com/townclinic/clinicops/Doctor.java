package com.townclinic.clinicops;

public class Doctor {
    private final String id;
    private final String name;
    private final Specialization specialization;
    private final int experience;
    private final Shift shift;

    private final java.util.List<String> bookedSlots = new java.util.ArrayList<>();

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

    public java.util.List<String> getBookedSlots() {
        return bookedSlots;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Specialization: %s | Experience: %d years | Shift: %s",
                id, name, specialization, experience, shift);
    }
}
