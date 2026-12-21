package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created only through PrescriptionBuilder (constructor is package-private).
 * Pattern tag: Builder (Creational) - Product
 */
public class Prescription implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final Appointment appointment;
    private final List<PrescriptionItem> items;
    private PrescriptionStatus status = PrescriptionStatus.PENDING;
    private String rejectReason;

    Prescription(String id, Appointment appointment, List<PrescriptionItem> items) {
        this.id = id; this.appointment = appointment; this.items = new ArrayList<>(items);
    }

    @Override public String getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public Patient getPatient() { return appointment.getPatient(); }
    public List<PrescriptionItem> getItems() { return Collections.unmodifiableList(items); }
    public PrescriptionStatus getStatus() { return status; }
    public String getRejectReason() { return rejectReason; }

    /** Open means the pharmacy can still dispense from it. */
    public boolean isOpen() {
        return status == PrescriptionStatus.PENDING || status == PrescriptionStatus.PARTIALLY_DISPENSED;
    }

    /** Recomputes the status from the items. A rejected prescription never changes status. */
    public void updateStatus() {
        if (status == PrescriptionStatus.REJECTED) return;
        boolean allDone = true, anyDone = false;
        for (PrescriptionItem i : items) {
            if (i.getRemaining() > 0) allDone = false;
            if (i.getDispensed() > 0) anyDone = true;
        }
        status = allDone ? PrescriptionStatus.DISPENSED
               : anyDone ? PrescriptionStatus.PARTIALLY_DISPENSED
               : PrescriptionStatus.PENDING;
    }

    /** Only a PENDING prescription (nothing dispensed yet) can be rejected. */
    public void reject(String reason) {
        if (status != PrescriptionStatus.PENDING)
            throw new ValidationException("Only a pending prescription can be rejected (status: " + status + ").");
        if (reason == null || reason.trim().isEmpty())
            throw new ValidationException("A rejection reason is required.");
        status = PrescriptionStatus.REJECTED;
        rejectReason = reason.trim();
    }
}
