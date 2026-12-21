package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.NotFoundException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Department;
import com.careflow.model.Doctor;
import com.careflow.model.Role;
import com.careflow.model.User;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class DoctorManager {
    private final UserManager users;
    private final List<Department> departments;

    public DoctorManager(UserManager users, List<Department> departments) {
        this.users = users;
        this.departments = departments;
    }

    public Department addDepartment(String name) {
        if (name == null || name.trim().isEmpty()) throw new ValidationException("Department name is required.");
        if (findDepartmentByName(name) != null) throw new ValidationException("Department \"" + name.trim() + "\" already exists.");
        int n = departments.size() + 1;
        while (findDepartment(String.format("DEP-%02d", n)) != null) n++;
        Department d = new Department(String.format("DEP-%02d", n), name.trim());
        departments.add(d);
        return d;
    }

    public Department findDepartment(String id) {
        for (Department d : departments) if (d.getId().equals(id)) return d;
        return null;
    }

    public Department findDepartmentByName(String name) {
        if (name == null) return null;
        for (Department d : departments) if (d.getName().equalsIgnoreCase(name.trim())) return d;
        return null;
    }

    public List<Department> getDepartments() { return Collections.unmodifiableList(new ArrayList<>(departments)); }

    public Doctor addDoctor(String name, String phone, String username, String password, Department department,
                            String specialty, double fee, LocalTime start, LocalTime end, int slotMinutes) {
        validateDetails(name, phone, department, specialty, fee, start, end, slotMinutes);
        Doctor d = (Doctor) users.createUser(Role.DOCTOR, name, username, password);
        d.setPhone(phone == null ? "" : phone.trim());
        d.setDepartment(department);
        d.setSpecialty(specialty.trim());
        d.setFee(fee);
        d.setStartTime(start);
        d.setEndTime(end);
        d.setSlotMinutes(slotMinutes);
        return d;
    }

    public void updateDoctor(Doctor d) {
        if (d == null) throw new ValidationException("Doctor data is missing.");
        findDoctorOrThrow(d.getId());
        validateDetails(d.getName(), d.getPhone(), d.getDepartment(), d.getSpecialty(), d.getFee(),
                d.getStartTime(), d.getEndTime(), d.getSlotMinutes());
    }

    public void deactivateDoctor(String id) { findDoctorOrThrow(id).setActive(false); }

    public void activateDoctor(String id) { findDoctorOrThrow(id).setActive(true); }

    public Doctor findDoctor(String id) {
        User u = users.findById(id);
        return u instanceof Doctor ? (Doctor) u : null;
    }

    public Doctor getDoctor(String id) { return findDoctorOrThrow(id); }

    public List<Doctor> getDoctors() {
        List<Doctor> out = new ArrayList<>();
        for (User u : users.getUsers()) if (u instanceof Doctor) out.add((Doctor) u);
        return out;
    }

    public List<Doctor> getActiveDoctors() {
        List<Doctor> out = new ArrayList<>();
        for (Doctor d : getDoctors()) if (d.isActive()) out.add(d);
        return out;
    }

    public List<Doctor> getDoctorsIn(Department department) {
        List<Doctor> out = new ArrayList<>();
        for (Doctor d : getActiveDoctors())
            if (d.getDepartment() != null && department != null && d.getDepartment().getId().equals(department.getId())) out.add(d);
        return out;
    }

    private Doctor findDoctorOrThrow(String id) {
        Doctor d = findDoctor(id);
        if (d == null) throw new NotFoundException("Doctor " + id + " does not exist.");
        return d;
    }

    private void validateDetails(String name, String phone, Department department, String specialty, double fee,
                                 LocalTime start, LocalTime end, int slotMinutes) {
        if (name == null || name.trim().isEmpty()) throw new ValidationException("Doctor name is required.");
        if (phone != null && !phone.trim().isEmpty()) PatientValidator.requirePhone(phone, "Phone");
        if (department == null || findDepartment(department.getId()) == null)
            throw new ValidationException("Choose an existing department.");
        if (specialty == null || specialty.trim().isEmpty()) throw new ValidationException("Specialty is required.");
        if (!(fee > 0)) throw new ValidationException("Consultation fee must be greater than zero.");
        if (start == null || end == null || !start.isBefore(end)) throw new ValidationException("Start time must be before end time.");
        if (slotMinutes < 5 || slotMinutes > 120) throw new ValidationException("Appointment length must be 5 to 120 minutes.");
        if (ChronoUnit.MINUTES.between(start, end) < slotMinutes)
            throw new ValidationException("Working hours are shorter than one appointment.");
    }
}
