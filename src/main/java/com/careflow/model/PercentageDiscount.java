package com.careflow.model;

import com.careflow.exception.ValidationException;

/**
 * Pattern tag: Decorator (Structural) - Concrete Decorator
 */
public class PercentageDiscount extends DiscountDecorator {
    private final double percent;

    public PercentageDiscount(Billable billable, double percent) {
        super(billable);
        if (!(percent >= 0 && percent <= 100)) throw new ValidationException("Discount must be between 0 and 100 %.");
        this.percent = percent;
    }

    @Override public double getAmount() { return billable.getAmount() * (1 - percent / 100.0); }
}
