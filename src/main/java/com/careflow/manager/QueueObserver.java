package com.careflow.manager;

/**
 * Behavioral pattern: Observer.
 * Problem: queue displays need updates after queue changes without being owned by QueueManager.
 * Choice: a one-method listener avoids coupling the manager to Swing; observers must manage their own lifecycle.
 */
public interface QueueObserver {
    void queueUpdated();
}
