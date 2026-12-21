package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.InvalidOperationException;
import com.careflow.exception.NotFoundException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Patient;
import com.careflow.model.state.BookedState;
import com.careflow.model.state.CancelledState;
import com.careflow.model.state.NoShowState;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Books appointments and keeps the list used to check doctor time slots.
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class AppointmentManager {
    private final List<Appointment> appointments;

    public AppointmentManager() { this(new ArrayList<>()); }

    /** Supplying a list allows the data layer to restore saved appointments. */
    public AppointmentManager(List<Appointment> appointments) {
        if (appointments == null) throw new ValidationException("Appointment list is required.");
        this.appointments = appointments;
    }

    public Appointment book(Patient patient, Doctor doctor, LocalDateTime time) {
        if (patient == null) throw new ValidationException("A patient is required.");
        if (doctor == null) throw new ValidationException("A doctor is required.");
        if (!doctor.isActive()) throw new InvalidOperationException("An inactive doctor cannot take appointments.");
        validateSlot(doctor, time, null);

        Appointment appointment = new Appointment(nextId(), patient, doctor, time);
        appointments.add(appointment);
        return appointment;
    }

    public void cancel(String id) {
        findById(id).cancel();
    }

    public void reschedule(String id, LocalDateTime newTime) {
        Appointment appointment = findById(id);
        if (!(appointment.getState() instanceof BookedState)) {
            throw new InvalidOperationException("Only a BOOKED appointment can be rescheduled.");
        }
        if (!appointment.getDoctor().isActive()) {
            throw new InvalidOperationException("An inactive doctor cannot take appointments.");
        }
        validateSlot(appointment.getDoctor(), newTime, appointment);
        appointment.reschedule(newTime);
    }

    /** Returns the bookable start times for this doctor on the selected date. */
    public List<LocalTime> getFreeSlots(Doctor doctor, LocalDate date) {
        if (doctor == null) throw new ValidationException("A doctor is required.");
        if (date == null) throw new ValidationException("A date is required.");

        List<LocalTime> free = new ArrayList<>();
        for (LocalTime slot = doctor.getStartTime(); doctor.isWorkingAt(LocalDateTime.of(date, slot));
             slot = slot.plusMinutes(doctor.getSlotMinutes())) {
            LocalDateTime time = LocalDateTime.of(date, slot);
            if (time.isAfter(LocalDateTime.now()) && !isTaken(doctor, time, null)) free.add(slot);
        }
        return free;
    }

    public Appointment findById(String id) {
        for (Appointment appointment : appointments) {
            if (appointment.getId().equals(id)) return appointment;
        }
        throw new NotFoundException("Appointment not found: " + id);
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(new ArrayList<>(appointments));
    }

    /** Compatibility accessor used by reporting and persistence-facing services. */
    public List<Appointment> getAll() {
        return getAppointments();
    }

    private String nextId() {
        return String.format("APT-%04d", appointments.size() + 1);
    }

    private void validateSlot(Doctor doctor, LocalDateTime time, Appointment beingMoved) {
        if (time == null) throw new ValidationException("Appointment time is required.");
        if (!time.isAfter(LocalDateTime.now())) {
            throw new InvalidOperationException("Appointment time must be in the future.");
        }
        if (!doctor.isWorkingAt(time) || !isOnSlotBoundary(doctor, time)) {
            throw new InvalidOperationException("That time is outside the doctor's available slots.");
        }
        if (isTaken(doctor, time, beingMoved)) {
            throw new InvalidOperationException("That appointment slot is already taken.");
        }
    }

    private boolean isOnSlotBoundary(Doctor doctor, LocalDateTime time) {
        if (time.getSecond() != 0 || time.getNano() != 0) return false;
        int minutesFromStart = time.getHour() * 60 + time.getMinute()
                - (doctor.getStartTime().getHour() * 60 + doctor.getStartTime().getMinute());
        return minutesFromStart >= 0 && minutesFromStart % doctor.getSlotMinutes() == 0;
    }

    private boolean isTaken(Doctor doctor, LocalDateTime time, Appointment except) {
        LocalDateTime end = time.plusMinutes(doctor.getSlotMinutes());
        for (Appointment existing : appointments) {
            if (existing == except || !existing.getDoctor().getId().equals(doctor.getId())) continue;
            if (existing.getState() instanceof CancelledState || existing.getState() instanceof NoShowState) continue;
            LocalDateTime existingEnd = existing.getDateTime().plusMinutes(existing.getDoctor().getSlotMinutes());
            if (time.isBefore(existingEnd) && existing.getDateTime().isBefore(end)) return true;
        }
        return false;
    }
}
