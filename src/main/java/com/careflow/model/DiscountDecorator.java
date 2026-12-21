package com.careflow.model;

import com.careflow.exception.ValidationException;

/**
 * Structural pattern: Decorator.
 * Problem: invoices need independent reductions that can be combined at runtime.
 * Choice: wraps the Billable contract instead of creating subclasses per discount combination; wrappers add indirection.
 *
 * Pattern tag: Decorator (Structural) - Decorator (abstract)
 */
public abstract class DiscountDecorator implements Billable {
    protected final Billable billable;

    protected DiscountDecorator(Billable billable) {
        if (billable == null) throw new ValidationException("Nothing to apply a discount to.");
        this.billable = billable;
    }

    @Override public String getDescription() { return billable.getDescription() + " (discounted)"; }
}
