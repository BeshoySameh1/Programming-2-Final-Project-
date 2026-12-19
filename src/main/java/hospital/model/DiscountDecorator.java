package hospital.model;

import hospital.exception.ValidationException;

/** Decorator pattern: wraps any Billable and changes the amount it reports. */
public abstract class DiscountDecorator implements Billable {
    protected final Billable billable;

    protected DiscountDecorator(Billable billable) {
        if (billable == null) throw new ValidationException("Nothing to apply a discount to.");
        this.billable = billable;
    }

    @Override public String getDescription() { return billable.getDescription() + " (discounted)"; }
}
