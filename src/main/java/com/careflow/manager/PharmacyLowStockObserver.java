package com.careflow.manager;

import com.careflow.model.Medicine;

/**
 * Behavioral pattern: Observer.
 * Problem: alerting dashboard or pharmacy screens when a medicine first reaches its reorder level.
 * Choice: a small callback keeps PharmacyManager independent from Swing; the trade-off is that observers
 * must be re-registered when a manager is rebuilt after rollback.
 *
 * Pattern tag: Observer (Behavioral) - Observer
 */
@FunctionalInterface
public interface PharmacyLowStockObserver {
    void lowStockReached(Medicine medicine);
}
