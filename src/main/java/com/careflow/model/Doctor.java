package com.careflow.model;



import java.util.Arrays;
import java.util.Collections;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Pattern tag: Factory Method (Creational) - Concrete Product
 */
public class Doctor extends User {
    private static final long serialVersionUID = 1L;
    private static final List<String> SCREENS =
            Collections.unmodifiableList(Arrays.asList("Overview", "Patient Queue", "Consultations", "Appointments", "Patients"));

    private String specialty = "General";
    private Department department;
    private double fee;
    private LocalTime startTime = LocalTime.of(9, 0);
    private LocalTime endTime = LocalTime.of(17, 0);
    private int slotMinutes = 30;

    public Doctor(String id, String name, String username, String password) {
        super(id, name, username, password);
    }

    public Doctor(String id, String name, double fee) {
        this(id, name, id.toLowerCase(), "changeme");
        this.fee = fee;
    }

    public boolean isWorkingAt(LocalDateTime time) {
        if (!isActive() || time == null) return false;
        LocalTime start = time.toLocalTime();
        LocalTime end = start.plusMinutes(slotMinutes);
        boolean wrapsPastMidnight = end.isBefore(start) || end.equals(LocalTime.MIDNIGHT);
        return !start.isBefore(startTime) && !wrapsPastMidnight && !end.isAfter(endTime);
    }

    @Override public Role getRole() { return Role.DOCTOR; }
    @Override public List<String> getScreens() { return SCREENS; }

    public String getSpecialty() { return specialty; }
    public Department getDepartment() { return department; }
    public double getFee() { return fee; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public int getSlotMinutes() { return slotMinutes; }

    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public void setDepartment(Department department) { this.department = department; }
    public void setFee(double fee) { this.fee = fee; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public void setSlotMinutes(int slotMinutes) { this.slotMinutes = slotMinutes; }
}
