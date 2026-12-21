package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.NotFoundException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Patient;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class PatientManager {
    private final List<Patient> patients;

    public PatientManager(List<Patient> patients) { this.patients = patients; }

    public String nextId() {
        int n = 1001 + patients.size();
        while (findById("P-" + n) != null) n++;
        return "P-" + n;
    }

    public Patient register(String name, String phone, String gender, String address, LocalDate dob,
                            String emergencyName, String emergencyPhone) {
        Patient p = new Patient(nextId(), clean(name), clean(phone), gender, clean(address), dob,
                clean(emergencyName), clean(emergencyPhone));
        addPatient(p);
        return p;
    }

    public void addPatient(Patient p) {
        PatientValidator.validate(p);
        if (findById(p.getId()) != null) throw new ValidationException("Duplicate patient id " + p.getId());
        if (findDuplicate(p) != null)
            throw new ValidationException("A patient named " + p.getName() + " with phone " + p.getPhone() + " already exists ("
                    + findDuplicate(p).getId() + ").");
        patients.add(p);
    }

    public void updatePatient(Patient p) {
        if (p == null) throw new ValidationException("Patient data is missing.");
        Patient stored = findById(p.getId());
        if (stored == null) throw new NotFoundException("Patient " + p.getId() + " does not exist.");
        PatientValidator.validate(p);
        if (findDuplicate(p) != null)
            throw new ValidationException("Another patient already has this name and phone (" + findDuplicate(p).getId() + ").");
        if (stored != p) patients.set(patients.indexOf(stored), p);
    }

    public void setActive(String id, boolean active) { getById(id).setActive(active); }

    public Patient findById(String id) {
        for (Patient p : patients) if (p.getId().equals(id)) return p;
        return null;
    }

    public Patient getById(String id) {
        Patient p = findById(id);
        if (p == null) throw new NotFoundException("Patient " + id + " does not exist.");
        return p;
    }

    public List<Patient> search(String text) {
        String t = text == null ? "" : text.trim().toLowerCase();
        List<Patient> out = new ArrayList<>();
        for (Patient p : patients)
            if (t.isEmpty() || p.getId().toLowerCase().contains(t) || p.getName().toLowerCase().contains(t)
                    || p.getPhone().contains(t)) out.add(p);
        out.sort(Comparator.comparing(p -> p.getName().toLowerCase()));
        return out;
    }

    public List<Patient> getAll() { return Collections.unmodifiableList(new ArrayList<>(patients)); }

    public int count() { return patients.size(); }

    private Patient findDuplicate(Patient p) {
        for (Patient x : patients)
            if (!x.getId().equals(p.getId()) && x.getName().trim().equalsIgnoreCase(p.getName().trim())
                    && x.getPhone().trim().equals(p.getPhone().trim())) return x;
        return null;
    }

    private static String clean(String s) { return s == null ? null : s.trim(); }
}
