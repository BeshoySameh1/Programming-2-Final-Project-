package com.careflow.model.state;

import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import java.time.LocalDateTime;

/**
 * State implementation: permits check-in, cancellation, no-show and validated rescheduling while booked.
 * Pattern tag: State (Behavioral) - Concrete State
 */
public class BookedState extends AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override public void checkIn(Appointment appointment) {
        appointment.setState(new CheckedInState());
    }

    @Override public void cancel(Appointment appointment) {
        appointment.setState(new CancelledState());
    }

    @Override public void markNoShow(Appointment appointment) {
        appointment.setState(new NoShowState());
    }

    @Override public void reschedule(Appointment appointment, LocalDateTime newTime) {
        if (newTime == null) throw new ValidationException("Appointment time is required.");
        appointment.setDateTime(newTime);
    }

    @Override public String getName() { return "BOOKED"; }
}
