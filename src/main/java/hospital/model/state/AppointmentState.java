package hospital.model.state;

import hospital.exception.InvalidOperationException;
import hospital.model.Appointment;
import java.io.Serializable;
import java.time.LocalDateTime;

/** Base state: actions not allowed by a concrete state fail clearly. */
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
