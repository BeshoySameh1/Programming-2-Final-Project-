package com.careflow.model;

import java.time.LocalDate;
import java.time.Period;

public class Patient extends Person {
    private static final long serialVersionUID = 1L;

    private String gender;
    private String address;
    private LocalDate dateOfBirth;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private boolean active = true;

    public Patient(String id, String name, String phone, String gender, String address,
                   LocalDate dateOfBirth, String emergencyContactName, String emergencyContactPhone) {
        super(id, name, phone);
        this.gender = gender;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public Patient(String id, String name) {
        this(id, name, "", "", "", null, "", "");
    }

    public int getAge() {
        return dateOfBirth == null ? 0 : Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public String getGender() { return gender; }
    public String getAddress() { return address; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getEmergencyContactName() { return emergencyContactName; }
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public boolean isActive() { return active; }

    public void setGender(String gender) { this.gender = gender; }
    public void setAddress(String address) { this.address = address; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setEmergencyContactName(String v) { this.emergencyContactName = v; }
    public void setEmergencyContactPhone(String v) { this.emergencyContactPhone = v; }
    public void setActive(boolean active) { this.active = active; }
}
