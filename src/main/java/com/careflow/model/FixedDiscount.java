package com.careflow.model;

import com.careflow.exception.ValidationException;

/**
 * Pattern tag: Decorator (Structural) - Concrete Decorator
 */
public class FixedDiscount extends DiscountDecorator {
    private final double value;

    public FixedDiscount(Billable billable, double value) {
        super(billable);
        if (!(value >= 0) || Double.isInfinite(value)) throw new ValidationException("Discount value cannot be negative.");
        this.value = value;
    }

    /** Never goes below zero. */
    @Override public double getAmount() { return Math.max(0, billable.getAmount() - value); }
}
