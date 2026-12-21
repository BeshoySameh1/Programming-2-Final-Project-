package com.careflow.model.state;

import com.careflow.model.Appointment;

/**
 * State implementation: permits completing the consultation and prevents cancellation or rescheduling.
 * Pattern tag: State (Behavioral) - Concrete State
 */
public class InProgressState extends AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override public void complete(Appointment appointment) {
        appointment.setState(new CompletedState());
    }

    @Override public String getName() { return "IN_PROGRESS"; }
}
