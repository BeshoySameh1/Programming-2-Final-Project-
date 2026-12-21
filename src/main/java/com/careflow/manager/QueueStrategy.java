package com.careflow.manager;

import com.careflow.model.QueueEntry;
import java.util.List;

/**
 * Behavioral pattern: Strategy.
 * Problem: clinics need to change queue ordering without changing queue workflow code.
 * Choice: interchangeable ordering algorithms keep FIFO and priority rules independent; callers must choose a rule.
 *
 * Pattern tag: Strategy (Behavioral) - Strategy
 */
public interface QueueStrategy {
    QueueEntry pickNext(List<QueueEntry> waiting);
}
