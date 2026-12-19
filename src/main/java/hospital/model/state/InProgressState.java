package hospital.model.state;

import hospital.model.Appointment;

public class InProgressState extends AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override public void complete(Appointment appointment) {
        appointment.setState(new CompletedState());
    }

    @Override public String getName() { return "IN_PROGRESS"; }
}
