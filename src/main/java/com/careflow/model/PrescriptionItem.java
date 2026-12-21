package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.io.Serializable;

public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Medicine medicine;
    private final String dosage;
    private final String frequency;
    private final int days;
    private final int quantity;
    private int dispensed;

    public PrescriptionItem(Medicine medicine, String dosage, String frequency, int days, int quantity) {
        if (medicine == null) throw new ValidationException("Medicine is required.");
        if (dosage == null || dosage.trim().isEmpty()) throw new ValidationException("Dosage is required.");
        if (frequency == null || frequency.trim().isEmpty()) throw new ValidationException("Frequency is required.");
        if (days <= 0) throw new ValidationException("Duration must be at least 1 day.");
        if (quantity <= 0) throw new ValidationException("Quantity must be at least 1.");
        this.medicine = medicine; this.dosage = dosage.trim(); this.frequency = frequency.trim();
        this.days = days; this.quantity = quantity;
    }

    public Medicine getMedicine() { return medicine; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public int getDays() { return days; }
    public int getQuantity() { return quantity; }
    public int getDispensed() { return dispensed; }
    public int getRemaining() { return quantity - dispensed; }

    /** Called by PharmacyManager after it has validated the quantity. */
    public void addDispensed(int q) {
        if (q < 0 || q > getRemaining()) throw new ValidationException("Invalid dispensed quantity: " + q);
        dispensed += q;
    }
}
