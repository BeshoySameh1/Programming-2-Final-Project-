package com.careflow.model;

import com.careflow.exception.ValidationException;

/**
 * Structural pattern: Decorator. Adds a fixed reduction while preserving the Billable interface.
 * Pattern tag: Decorator (Structural) - Concrete Decorator
 */
public class FixedDiscountDecorator extends DiscountDecorator {
    private final double value;

    public FixedDiscountDecorator(Billable billable, double value) {
        super(billable);
        if (!(value >= 0) || Double.isInfinite(value)) throw new ValidationException("Discount value cannot be negative.");
        this.value = value;
    }

    @Override public double getAmount() { return Math.max(0, billable.getAmount() - value); }
}
