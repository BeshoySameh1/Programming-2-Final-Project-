package com.careflow.model.state;

/**
 * Terminal State implementation: a no-show visit rejects further lifecycle changes.
 * Pattern tag: State (Behavioral) - Concrete State
 */
public class NoShowState extends AppointmentState {
    private static final long serialVersionUID = 1L;
    @Override public String getName() { return "NO_SHOW"; }
}
