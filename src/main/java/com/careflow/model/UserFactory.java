package com.careflow.model;

import com.careflow.exception.ValidationException;

/**
 * Creational pattern: Factory Method.
 * Problem: account workflows need a role-specific User without constructing role subclasses in the UI.
 * Choice: one factory centralizes role construction and keeps callers role-agnostic; adding a role updates this switch.
 *
 * Pattern tag: Factory Method (Creational) - Creator (static factory method)
 */
public final class UserFactory {
    private UserFactory() { }

    public static User createUser(Role role, String id, String name, String username, String password) {
        if (role == null) throw new ValidationException("Role is required.");
        switch (role) {
            case ADMIN:        return new Admin(id, name, username, password);
            case RECEPTIONIST: return new Receptionist(id, name, username, password);
            case DOCTOR:       return new Doctor(id, name, username, password);
            case PHARMACIST:   return new Pharmacist(id, name, username, password);
            case ACCOUNTANT:   return new Accountant(id, name, username, password);
            default:           throw new ValidationException("Unsupported role: " + role);
        }
    }
}
