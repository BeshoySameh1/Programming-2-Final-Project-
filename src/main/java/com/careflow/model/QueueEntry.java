package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDateTime;

/** A patient's place in the waiting room queue. */
public class QueueEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int token;
    private final Appointment appointment;
    private final Priority priority;
    private final LocalDateTime checkInTime;
    private int missedCalls;

    public QueueEntry(int token, Appointment appointment, Priority priority, LocalDateTime checkInTime) {
        if (token <= 0) throw new ValidationException("Queue token must be positive.");
        if (appointment == null) throw new ValidationException("Queue entry needs an appointment.");
        if (priority == null) throw new ValidationException("Queue priority is required.");
        if (checkInTime == null) throw new ValidationException("Check-in time is required.");
        this.token = token;
        this.appointment = appointment;
        this.priority = priority;
        this.checkInTime = checkInTime;
    }

    public int getToken() { return token; }
    public Appointment getAppointment() { return appointment; }
    public Priority getPriority() { return priority; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public int getMissedCalls() { return missedCalls; }
    public void recordMissedCall() { missedCalls++; }
}
