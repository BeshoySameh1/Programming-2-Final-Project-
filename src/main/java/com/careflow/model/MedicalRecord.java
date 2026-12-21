package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final double MIN_TEMP = 30.0, MAX_TEMP = 45.0;

    private final String id;
    private final Appointment appointment;
    private final String symptoms;
    private final double temperature;      // Celsius
    private final String bloodPressure;    // e.g. "120/80", may be blank
    private final String diagnosis;
    private final String notes;
    private final List<String> tests = new ArrayList<>();
    private final LocalDateTime createdAt = LocalDateTime.now();

    public MedicalRecord(String id, Appointment appointment, String symptoms, double temperature,
                         String bloodPressure, String diagnosis, String notes) {
        if (id == null || id.trim().isEmpty()) throw new ValidationException("Record id is required.");
        if (appointment == null) throw new ValidationException("A record must belong to an appointment.");
        if (diagnosis == null || diagnosis.trim().isEmpty()) throw new ValidationException("Diagnosis is required.");
        if (!(temperature >= MIN_TEMP && temperature <= MAX_TEMP))   // also rejects NaN
            throw new ValidationException("Temperature must be between " + MIN_TEMP + " and " + MAX_TEMP + " C.");
        String bp = bloodPressure == null ? "" : bloodPressure.trim();
        if (!bp.isEmpty() && !bp.matches("\\d{2,3}/\\d{2,3}"))
            throw new ValidationException("Blood pressure must look like 120/80.");
        this.id = id; this.appointment = appointment;
        this.symptoms = symptoms == null ? "" : symptoms.trim();
        this.temperature = temperature; this.bloodPressure = bp;
        this.diagnosis = diagnosis.trim();
        this.notes = notes == null ? "" : notes.trim();
    }

    public void requestTest(String test) {
        if (test == null || test.trim().isEmpty()) throw new ValidationException("Test name is required.");
        tests.add(test.trim());
    }

    public String getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public Patient getPatient() { return appointment.getPatient(); }
    public String getSymptoms() { return symptoms; }
    public double getTemperature() { return temperature; }
    public String getBloodPressure() { return bloodPressure; }
    public String getDiagnosis() { return diagnosis; }
    public String getNotes() { return notes; }
    public List<String> getTests() { return Collections.unmodifiableList(tests); }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
