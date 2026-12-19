package hospital.model.state;

import hospital.model.Appointment;

public class CheckedInState extends AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override public void start(Appointment appointment) {
        appointment.setState(new InProgressState());
    }

    @Override public void cancel(Appointment appointment) {
        appointment.setState(new CancelledState());
    }

    @Override public void markNoShow(Appointment appointment) {
        appointment.setState(new NoShowState());
    }

    @Override public String getName() { return "CHECKED_IN"; }
}
