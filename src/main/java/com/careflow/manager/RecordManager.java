package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.ValidationException;
import com.careflow.model.MedicalRecord;
import com.careflow.model.Patient;
import com.careflow.model.Prescription;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class RecordManager {
    private final List<MedicalRecord> records;
    private final List<Prescription> prescriptions;

    public RecordManager() { this(new ArrayList<>(), new ArrayList<>()); }

    /** Used by persistence (Member 1) to hand in the loaded lists. */
    public RecordManager(List<MedicalRecord> records, List<Prescription> prescriptions) {
        this.records = records;
        this.prescriptions = prescriptions;
    }

    public String nextRecordId() { return String.format("MR-%04d", records.size() + 1); }
    public String nextPrescriptionId() { return String.format("RX-%04d", prescriptions.size() + 1); }

    public void addRecord(MedicalRecord r) {
        if (r == null) throw new ValidationException("Record cannot be null.");
        for (MedicalRecord x : records) {
            if (x.getId().equals(r.getId())) throw new ValidationException("Duplicate record id " + r.getId());
            if (x.getAppointment().getId().equals(r.getAppointment().getId()))
                throw new ValidationException("Appointment " + r.getAppointment().getId() + " already has a medical record.");
        }
        records.add(r);
    }

    public void addPrescription(Prescription p) {
        if (p == null) throw new ValidationException("Prescription cannot be null.");
        for (Prescription x : prescriptions)
            if (x.getId().equals(p.getId())) throw new ValidationException("Duplicate prescription id " + p.getId());
        prescriptions.add(p);
    }

    /** Newest first. */
    public List<MedicalRecord> getHistory(Patient patient) {
        List<MedicalRecord> out = new ArrayList<>();
        if (patient == null) return out;
        for (MedicalRecord r : records)
            if (r.getPatient().getId().equals(patient.getId())) out.add(r);
        out.sort(Comparator.comparing(MedicalRecord::getCreatedAt).reversed());
        return out;
    }

    public List<Prescription> getPrescriptionsFor(Patient patient) {
        List<Prescription> out = new ArrayList<>();
        if (patient == null) return out;
        for (Prescription p : prescriptions)
            if (p.getPatient().getId().equals(patient.getId())) out.add(p);
        return out;
    }

    /** Prescriptions the pharmacy can still work on (PENDING or PARTIALLY_DISPENSED). */
    public List<Prescription> getPending() {
        List<Prescription> out = new ArrayList<>();
        for (Prescription p : prescriptions) if (p.isOpen()) out.add(p);
        return out;
    }

    public Prescription findPrescription(String id) {
        for (Prescription p : prescriptions) if (p.getId().equals(id)) return p;
        return null;
    }

    public List<MedicalRecord> getRecords() { return Collections.unmodifiableList(new ArrayList<>(records)); }
    public List<Prescription> getPrescriptions() { return Collections.unmodifiableList(new ArrayList<>(prescriptions)); }
}
