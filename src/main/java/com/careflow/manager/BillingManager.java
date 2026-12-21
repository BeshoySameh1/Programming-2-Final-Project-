package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import com.careflow.model.Invoice;
import com.careflow.model.InvoiceItem;
import com.careflow.model.InvoiceBuilder;
import com.careflow.model.InvoiceStatus;
import com.careflow.model.Patient;
import com.careflow.model.Payment;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class BillingManager {
    private final List<Invoice> invoices;

    public BillingManager() { this(new ArrayList<>()); }
    public BillingManager(List<Invoice> invoices) { this.invoices = invoices; }

    /** Creates the consultation invoice (doctor's fee). Calling it twice returns the existing one. */
    public Invoice createInvoice(Appointment a) {
        requireAppointment(a);
        List<Invoice> existing = findByAppointment(a);
        if (!existing.isEmpty()) return existing.get(0);
        Invoice inv = newInvoice(a);
        inv.addItem(new InvoiceItem("Consultation fee - " + a.getDoctor().getName(), a.getDoctor().getFee()));
        return inv;
    }

    /** Adds items to the appointment's open invoice; if it is already PAID (or none exists) a new invoice is opened. */
    public Invoice addItems(Appointment a, List<InvoiceItem> items) {
        requireAppointment(a);
        if (items == null || items.isEmpty()) throw new ValidationException("No items to add.");
        Invoice target = null;
        for (Invoice i : findByAppointment(a))
            if (i.getStatus() != InvoiceStatus.PAID) { target = i; break; }
        if (target == null) target = newInvoice(a);
        for (InvoiceItem it : items) target.addItem(it);
        return target;
    }

    public void applyDiscount(Invoice invoice, double percent) {
        requireInvoice(invoice);
        invoice.setDiscountPercent(percent);
    }

    public void applyFixedDiscount(Invoice invoice, double value) {
        requireInvoice(invoice);
        invoice.setDiscountValue(value);
    }

    public void recordPayment(Invoice invoice, double amount, String method) {
        requireInvoice(invoice);
        if (!(amount > 0)) throw new ValidationException("Payment amount must be greater than zero.");
        if (invoice.getStatus() == InvoiceStatus.PAID) throw new ValidationException("Invoice " + invoice.getId() + " is already paid.");
        if (amount > invoice.getBalance() + 0.005)
            throw new ValidationException("Payment exceeds the remaining balance of " + invoice.getBalance() + ".");
        invoice.addPayment(new Payment(amount, LocalDateTime.now(), method));
    }

    /** Sum of payments received between the two dates (inclusive). */
    public double getRevenue(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) throw new ValidationException("Invalid date range.");
        double sum = 0;
        for (Invoice i : invoices)
            for (Payment p : i.getPayments()) {
                LocalDate d = p.getDate().toLocalDate();
                if (!d.isBefore(from) && !d.isAfter(to)) sum += p.getAmount();
            }
        return Math.round(sum * 100.0) / 100.0;
    }

    public List<Invoice> getUnpaid() {
        List<Invoice> out = new ArrayList<>();
        for (Invoice i : invoices) if (i.getStatus() != InvoiceStatus.PAID) out.add(i);
        return out;
    }

    public List<Invoice> getInvoicesFor(Patient patient) {
        List<Invoice> out = new ArrayList<>();
        if (patient == null) return out;
        for (Invoice i : invoices) if (i.getPatient().getId().equals(patient.getId())) out.add(i);
        return out;
    }

    public List<Invoice> findByAppointment(Appointment a) {
        List<Invoice> out = new ArrayList<>();
        for (Invoice i : invoices) if (i.getAppointment().getId().equals(a.getId())) out.add(i);
        return out;
    }

    public Invoice findById(String id) {
        for (Invoice i : invoices) if (i.getId().equals(id)) return i;
        return null;
    }

    public List<Invoice> getAll() { return Collections.unmodifiableList(new ArrayList<>(invoices)); }

    private Invoice newInvoice(Appointment a) {
        Invoice inv = new InvoiceBuilder()
                .setId(String.format("INV-%d-%04d", LocalDate.now().getYear(), invoices.size() + 1))
                .setAppointment(a)
                .build();
        invoices.add(inv);
        return inv;
    }

    private static void requireAppointment(Appointment a) {
        if (a == null) throw new ValidationException("Appointment not found.");
    }
    private static void requireInvoice(Invoice i) {
        if (i == null) throw new ValidationException("Invoice not found.");
    }
}
