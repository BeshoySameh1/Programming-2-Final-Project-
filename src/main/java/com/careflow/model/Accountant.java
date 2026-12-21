package com.careflow.model;



import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Pattern tag: Factory Method (Creational) - Concrete Product
 */
public class Accountant extends User {
    private static final long serialVersionUID = 1L;
    private static final List<String> SCREENS = Collections.unmodifiableList(Arrays.asList("Overview", "Billing", "Reports"));

    public Accountant(String id, String name, String username, String password) {
        super(id, name, username, password);
    }

    @Override public Role getRole() { return Role.ACCOUNTANT; }
    @Override public List<String> getScreens() { return SCREENS; }
}
