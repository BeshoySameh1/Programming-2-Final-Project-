package com.careflow.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

/**
 * Pattern tag: Factory Method (Creational) - Product (abstract)
 */
public abstract class User extends Person {
    private static final long serialVersionUID = 1L;

    private final String username;
    private final String salt;
    private String passwordHash;
    private boolean active = true;

    protected User(String id, String name, String username, String password) {
        super(id, name, "");
        this.username = username;
        this.salt = newSalt();
        this.passwordHash = hash(password, salt);
    }

    public abstract Role getRole();

    public abstract List<String> getScreens();

    public boolean canAccess(String screen) { return getScreens().contains(screen); }

    public boolean checkPassword(String password) {
        return password != null && passwordHash.equals(hash(password, salt));
    }

    public void changePassword(String newPassword) { this.passwordHash = hash(newPassword, salt); }

    public String getUsername() { return username; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    private static String newSalt() {
        byte[] b = new byte[12];
        new SecureRandom().nextBytes(b);
        return Base64.getEncoder().encodeToString(b);
    }

    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(out);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
