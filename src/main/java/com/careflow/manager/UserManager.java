package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.AccessDeniedException;
import com.careflow.exception.NotFoundException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Admin;
import com.careflow.model.Role;
import com.careflow.model.User;
import com.careflow.model.UserFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class UserManager {
    private final List<User> users;
    private User currentUser;

    public UserManager(List<User> users) { this.users = users; }

    public User login(String username, String password) {
        User u = findByUsername(username);
        if (u != null && u.isActive() && u.checkPassword(password)) {
            currentUser = u;
            return u;
        }
        return null;
    }

    public void logout() { currentUser = null; }

    public User getCurrentUser() { return currentUser; }

    public boolean isLoggedIn() { return currentUser != null; }

    public void checkAccess(String screen) {
        if (currentUser == null) throw new AccessDeniedException("Please log in first.");
        if (!currentUser.canAccess(screen))
            throw new AccessDeniedException(currentUser.getRole().getDisplayName() + " is not allowed to use \"" + screen + "\".");
    }

    public void checkRole(Role... allowed) {
        if (currentUser == null) throw new AccessDeniedException("Please log in first.");
        for (Role r : allowed) if (currentUser.getRole() == r) return;
        throw new AccessDeniedException(currentUser.getRole().getDisplayName() + " is not allowed to perform this operation.");
    }

    public void restoreSession(String userId) {
        User u = userId == null ? null : findById(userId);
        currentUser = (u != null && u.isActive()) ? u : null;
    }

    public User createUser(Role role, String name, String username, String password) {
        return createUser(role, nextId(role), name, username, password);
    }

    public User createUser(Role role, String id, String name, String username, String password) {
        validateAccount(role, name, username, password);
        if (findById(id) != null) throw new ValidationException("Duplicate user id " + id);
        User u = UserFactory.createUser(role, id, name.trim(), username.trim(), password);
        users.add(u);
        return u;
    }

    public void changePassword(String id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6)
            throw new ValidationException("Password must be at least 6 characters.");
        getById(id).changePassword(newPassword);
    }

    public void setActive(String id, boolean active) {
        User u = getById(id);
        if (!active && u instanceof Admin && countActiveAdmins() <= 1 && u.isActive())
            throw new ValidationException("The last active administrator cannot be deactivated.");
        u.setActive(active);
    }

    public User findById(String id) {
        for (User u : users) if (u.getId().equals(id)) return u;
        return null;
    }

    public User getById(String id) {
        User u = findById(id);
        if (u == null) throw new NotFoundException("User " + id + " does not exist.");
        return u;
    }

    public User findByUsername(String username) {
        if (username == null) return null;
        String t = username.trim();
        for (User u : users) if (u.getUsername().equalsIgnoreCase(t)) return u;
        return null;
    }

    public List<User> getUsers() { return Collections.unmodifiableList(new ArrayList<>(users)); }

    public List<User> getUsers(Role role) {
        List<User> out = new ArrayList<>();
        for (User u : users) if (u.getRole() == role) out.add(u);
        return out;
    }

    private void validateAccount(Role role, String name, String username, String password) {
        if (role == null) throw new ValidationException("Role is required.");
        if (name == null || name.trim().isEmpty()) throw new ValidationException("Full name is required.");
        if (username == null || !username.trim().matches("[A-Za-z0-9_.]{3,20}"))
            throw new ValidationException("Username must be 3-20 letters, digits, dot or underscore.");
        if (password == null || password.length() < 6)
            throw new ValidationException("Password must be at least 6 characters.");
        if (findByUsername(username) != null)
            throw new ValidationException("Username \"" + username.trim() + "\" is already used.");
    }

    private String nextId(Role role) {
        String prefix = role == Role.DOCTOR ? "D-" : "U-";
        int n = 1;
        while (findById(String.format("%s%03d", prefix, n)) != null) n++;
        return String.format("%s%03d", prefix, n);
    }

    private int countActiveAdmins() {
        int c = 0;
        for (User u : users) if (u instanceof Admin && u.isActive()) c++;
        return c;
    }
}
