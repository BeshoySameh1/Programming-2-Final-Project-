package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.util.ArrayList;
import java.util.List;

/**
 * Creational pattern: Builder.
 * Problem: prescription lines and appointment details are optional while a form is being assembled.
 * Choice: fluent assembly validates once in build(); the trade-off is one extra builder type.
 *
 * Pattern tag: Builder (Creational) - Builder
 */
public class PrescriptionBuilder {
    private String id;
    private Appointment appointment;
    private final List<PrescriptionItem> items = new ArrayList<>();

    public PrescriptionBuilder setId(String id) { this.id = id; return this; }
    public PrescriptionBuilder setAppointment(Appointment a) { this.appointment = a; return this; }

    public PrescriptionBuilder addItem(PrescriptionItem item) {
        if (item == null) throw new ValidationException("Prescription item cannot be null.");
        items.add(item);
        return this;
    }

    public boolean hasItems() { return !items.isEmpty(); }

    public Prescription build() {
        if (id == null || id.trim().isEmpty()) throw new ValidationException("Prescription id is required.");
        if (appointment == null) throw new ValidationException("Prescription must belong to an appointment.");
        if (items.isEmpty()) throw new ValidationException("A prescription needs at least one medication.");
        return new Prescription(id, appointment, items);
    }
}
