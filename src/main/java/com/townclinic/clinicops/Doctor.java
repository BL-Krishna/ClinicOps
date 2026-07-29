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

    public boolean isSlotInShift(String slot) {
        if (this.shift == Shift.BOTH) {
            return true;
        }

        // Morning slots start with 09:, 10:, 11:, 12:
        boolean isMorningSlot = slot.startsWith("09:") || slot.startsWith("10:") || slot.startsWith("11:") || slot.startsWith("12:");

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
