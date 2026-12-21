package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pattern tag: Builder (Creational) - Product
 * Pattern tag: Decorator (Structural) - Concrete Component
 */
public class Invoice implements Billable, Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;
    private static final double EPS = 0.005;

    private final String id;
    private final Appointment appointment;
    private final List<InvoiceItem> items = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private double discountPercent;
    private double discountValue;
    private final LocalDateTime createdAt = LocalDateTime.now();

    public Invoice(String id, Appointment appointment) {
        if (id == null || id.trim().isEmpty()) throw new ValidationException("Invoice id is required.");
        if (appointment == null) throw new ValidationException("An invoice must belong to an appointment.");
        this.id = id; this.appointment = appointment;
    }

    @Override public String getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public Patient getPatient() { return appointment.getPatient(); }
    public List<InvoiceItem> getItems() { return Collections.unmodifiableList(items); }
    public List<Payment> getPayments() { return Collections.unmodifiableList(payments); }
    public double getDiscountPercent() { return discountPercent; }
    public double getDiscountValue() { return discountValue; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void addItem(InvoiceItem item) {
        if (item == null) throw new ValidationException("Invoice item cannot be null.");
        if (getStatus() == InvoiceStatus.PAID) throw new ValidationException("Invoice " + id + " is already paid and closed.");
        items.add(item);
    }

    /** Discounts are only allowed while nothing is paid, so the balance can never go negative. */
    public void setDiscountPercent(double percent) {
        requireUnpaid();
        if (!(percent >= 0 && percent <= 100)) throw new ValidationException("Discount must be between 0 and 100 %.");
        discountPercent = percent;
    }

    public void setDiscountValue(double value) {
        requireUnpaid();
        if (!(value >= 0) || value > getAmount() + EPS)
            throw new ValidationException("Fixed discount must be between 0 and the subtotal (" + round2(getAmount()) + ").");
        discountValue = value;
    }

    public void addPayment(Payment p) {
        if (p == null) throw new ValidationException("Payment cannot be null.");
        double balance = getBalance();
        if (p.getAmount() > balance + EPS)
            throw new ValidationException("Payment " + round2(p.getAmount()) + " exceeds the remaining balance " + balance + ".");
        payments.add(p);
    }

    /** Subtotal: sum of items, before any discount. (Billable) */
    @Override public double getAmount() {
        double sum = 0;
        for (InvoiceItem i : items) sum += i.getAmount();
        return sum;
    }

    @Override public String getDescription() { return "Invoice " + id; }

    /** Total after discounts, calculated by wrapping this invoice in Decorators. */
    public double getTotal() {
        Billable b = this;
        if (discountPercent > 0) b = new PercentageDiscountDecorator(b, discountPercent);
        if (discountValue > 0) b = new FixedDiscountDecorator(b, discountValue);
        return round2(b.getAmount());
    }

    public double getPaid() {
        double sum = 0;
        for (Payment p : payments) sum += p.getAmount();
        return round2(sum);
    }

    public double getBalance() { return round2(Math.max(0, getTotal() - getPaid())); }

    public InvoiceStatus getStatus() {
        if (!items.isEmpty() && getBalance() < EPS) return InvoiceStatus.PAID;
        if (getPaid() < EPS) return InvoiceStatus.UNPAID;
        return InvoiceStatus.PARTIALLY_PAID;
    }

    private void requireUnpaid() {
        if (getStatus() != InvoiceStatus.UNPAID)
            throw new ValidationException("Discounts can only be applied to an unpaid invoice (status: " + getStatus() + ").");
    }

    static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}
