package com.careflow.model;

import com.careflow.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDateTime;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    private final double amount;
    private final LocalDateTime date;
    private final String method;

    public Payment(double amount, LocalDateTime date, String method) {
        if (!(amount > 0) || Double.isInfinite(amount)) throw new ValidationException("Payment amount must be greater than zero.");
        if (date == null) throw new ValidationException("Payment date is required.");
        if (method == null || method.trim().isEmpty()) throw new ValidationException("Payment method is required.");
        this.amount = amount; this.date = date; this.method = method.trim();
    }
    public double getAmount() { return amount; }
    public LocalDateTime getDate() { return date; }
    public String getMethod() { return method; }
}
