package com.careflow.model.state;

/** Terminal State implementation: a cancelled visit rejects further lifecycle changes. */
public class CancelledState extends AppointmentState {
    private static final long serialVersionUID = 1L;
    @Override public String getName() { return "CANCELLED"; }
}
