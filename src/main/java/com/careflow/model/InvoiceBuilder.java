package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.util.ArrayList;
import java.util.List;

/**
 * Creational pattern: Builder.
 * Problem: invoices may include a consultation, multiple medicines and optional discounts.
 * Choice: fluent assembly keeps those optional steps out of a long constructor; it costs one builder type.
 *
 * Pattern tag: Builder (Creational) - Builder
 */
public class InvoiceBuilder {
    private String id;
    private Appointment appointment;
    private final List<InvoiceItem> items = new ArrayList<>();
    private Double discountPercent;
    private Double discountValue;

    public InvoiceBuilder setId(String id) { this.id = id; return this; }
    public InvoiceBuilder setAppointment(Appointment appointment) { this.appointment = appointment; return this; }
    public InvoiceBuilder addItem(InvoiceItem item) {
        if (item == null) throw new ValidationException("Invoice item cannot be null.");
        items.add(item);
        return this;
    }
    public InvoiceBuilder setDiscountPercent(double value) { discountPercent = value; return this; }
    public InvoiceBuilder setDiscountValue(double value) { discountValue = value; return this; }

    public Invoice build() {
        if (id == null || id.trim().isEmpty()) throw new ValidationException("Invoice id is required.");
        if (appointment == null) throw new ValidationException("An invoice must belong to an appointment.");
        Invoice invoice = new Invoice(id, appointment);
        for (InvoiceItem item : items) invoice.addItem(item);
        if (discountPercent != null) invoice.setDiscountPercent(discountPercent);
        if (discountValue != null) invoice.setDiscountValue(discountValue);
        return invoice;
    }
}
