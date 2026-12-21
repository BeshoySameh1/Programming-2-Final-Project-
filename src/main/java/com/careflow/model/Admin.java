package com.careflow.model;

import java.util.List;

public class Admin extends User {
    private static final long serialVersionUID = 1L;
    private static final List<String> SCREENS = List.of("Overview", "Patients", "Appointments", "Patient Queue", "Consultations", "Pharmacy", "Billing", "Reports", "Doctors", "Users & Settings");

    public Admin(String id, String name, String username, String password) {
        super(id, name, username, password);
    }

    @Override public Role getRole() { return Role.ADMIN; }
    @Override public List<String> getScreens() { return SCREENS; }
}
