package com.townclinic.clinicops;

public enum Specialization {
    CARDIOLOGY("Cardiology"),
    PEDIATRICS("Pediatrics"),
    ORTHOPEDICS("Orthopedics"),
    DERMATOLOGY("Dermatology"),
    GENERAL_MEDICINE("General Medicine");

    private final String displayName;

    Specialization(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
