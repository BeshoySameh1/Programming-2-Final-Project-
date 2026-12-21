package com.careflow.model;

import com.careflow.exception.ValidationException;
import com.careflow.model.state.AppointmentState;
import com.careflow.model.state.BookedState;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * One booking between a patient and a doctor. Its state controls valid actions.
 * Pattern tag: State (Behavioral) - Context
 */
public class Appointment implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final Patient patient;
    private final Doctor doctor;
    private LocalDateTime dateTime;
    private AppointmentState state;

    /** Kept for the clinical-record module's existing sample data. */
    public Appointment(String id, Patient patient, Doctor doctor) {
        this(id, patient, doctor, LocalDateTime.now());
    }

    public Appointment(String id, Patient patient, Doctor doctor, LocalDateTime dateTime) {
        if (id == null || id.trim().isEmpty()) throw new ValidationException("Appointment id is required.");
        if (patient == null) throw new ValidationException("A patient is required.");
        if (doctor == null) throw new ValidationException("A doctor is required.");
        if (dateTime == null) throw new ValidationException("Appointment time is required.");

        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;
        this.state = new BookedState();
    }

    @Override public String getId() { return id; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getDateTime() { return dateTime; }
    public AppointmentState getState() { return state; }
    public String getStatus() { return state.getName(); }

    public void checkIn() { state.checkIn(this); }
    public void start() { state.start(this); }
    public void complete() { state.complete(this); }
    public void cancel() { state.cancel(this); }
    public void markNoShow() { state.markNoShow(this); }
    public void reschedule(LocalDateTime newTime) { state.reschedule(this, newTime); }

    /** State objects call this only after an action is allowed. */
    public void setState(AppointmentState state) {
        if (state == null) throw new ValidationException("Appointment state is required.");
        this.state = state;
    }

    /** Used by the booked state after AppointmentManager validates the new slot. */
    public void setDateTime(LocalDateTime dateTime) {
        if (dateTime == null) throw new ValidationException("Appointment time is required.");
        this.dateTime = dateTime;
    }
}
