package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.io.Serializable;

public class InvoiceItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String description;
    private final double amount;

    public InvoiceItem(String description, double amount) {
        if (description == null || description.trim().isEmpty()) throw new ValidationException("Item description is required.");
        if (amount < 0 || Double.isNaN(amount) || Double.isInfinite(amount))
            throw new ValidationException("Item amount must be zero or more.");
        this.description = description.trim(); this.amount = amount;
    }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
}
