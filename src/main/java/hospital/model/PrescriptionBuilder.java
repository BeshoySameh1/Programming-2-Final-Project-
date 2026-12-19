package hospital.model;

import hospital.exception.ValidationException;
import java.util.ArrayList;
import java.util.List;

/** Builder pattern: collects the parts of a prescription and validates them once, in build(). */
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
        if (id == null || id.isBlank()) throw new ValidationException("Prescription id is required.");
        if (appointment == null) throw new ValidationException("Prescription must belong to an appointment.");
        if (items.isEmpty()) throw new ValidationException("A prescription needs at least one medication.");
        return new Prescription(id, appointment, items);
    }
}
