package com.careflow.model.state;

import com.careflow.exception.InvalidOperationException;
import com.careflow.model.Appointment;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Behavioral pattern: State.
 * Problem: appointment actions are legal only at specific points in the visit lifecycle.
 * Choice: each state owns its transitions so invalid actions fail at the domain boundary; there are several small state types.
 *
 * Pattern tag: State (Behavioral) - State (abstract)
 */
public abstract class AppointmentState implements Serializable {
    private static final long serialVersionUID = 1L;

    public void checkIn(Appointment appointment) { invalid("check in"); }
    public void start(Appointment appointment) { invalid("start"); }
    public void complete(Appointment appointment) { invalid("complete"); }
    public void cancel(Appointment appointment) { invalid("cancel"); }
    public void markNoShow(Appointment appointment) { invalid("mark as no-show"); }
    public void reschedule(Appointment appointment, LocalDateTime newTime) { invalid("reschedule"); }

    public abstract String getName();

    private void invalid(String action) {
        throw new InvalidOperationException("Cannot " + action + " a " + getName() + " appointment.");
    }
}
