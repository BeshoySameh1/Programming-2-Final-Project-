package com.careflow.manager;

import com.careflow.exception.ValidationException;
import com.careflow.model.Patient;
import java.time.LocalDate;

public final class PatientValidator {
    public static final String PHONE_REGEX = "01[0-9]{9}";

    private PatientValidator() { }

    public static void validate(Patient p) {
        if (p == null) throw new ValidationException("Patient data is missing.");
        validate(p.getName(), p.getPhone(), p.getDateOfBirth(), p.getAddress(),
                p.getEmergencyContactName(), p.getEmergencyContactPhone());
    }

    public static void validate(String name, String phone, LocalDate dob, String address,
                                String emergencyName, String emergencyPhone) {
        if (isBlank(name) || name.trim().length() < 2)
            throw new ValidationException("Patient name is required (at least 2 characters).");
        if (!name.trim().matches("[\\p{L} .'-]+"))
            throw new ValidationException("Patient name can contain only letters and spaces.");
        requirePhone(phone, "Phone");
        if (dob == null) throw new ValidationException("Date of birth is required.");
        if (dob.isAfter(LocalDate.now())) throw new ValidationException("Date of birth cannot be in the future.");
        if (dob.isBefore(LocalDate.now().minusYears(130))) throw new ValidationException("Date of birth is not realistic.");
        if (isBlank(address)) throw new ValidationException("Address is required.");
        if (isBlank(emergencyName)) throw new ValidationException("Emergency contact name is required.");
        requirePhone(emergencyPhone, "Emergency contact phone");
    }

    public static void requirePhone(String phone, String label) {
        if (isBlank(phone) || !phone.trim().matches(PHONE_REGEX))
            throw new ValidationException(label + " must be 11 digits and start with 01.");
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
