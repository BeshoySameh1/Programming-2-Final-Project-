package com.careflow.model;

public enum Role {
    ADMIN("Administrator"),
    RECEPTIONIST("Receptionist"),
    DOCTOR("Doctor"),
    PHARMACIST("Pharmacist"),
    ACCOUNTANT("Accountant");

    private final String displayName;

    Role(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

    public static Role fromDisplayName(String text) {
        for (Role r : values())
            if (r.displayName.equalsIgnoreCase(text) || r.name().equalsIgnoreCase(text)) return r;
        throw new com.careflow.exception.ValidationException("Unknown role: " + text);
    }
}
