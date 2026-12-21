package com.careflow.manager;

import com.careflow.model.QueueEntry;
import java.util.List;

/**
 * Strategy implementation: chooses patients in check-in order.
 * Pattern tag: Strategy (Behavioral) - Concrete Strategy
 */
public class FifoStrategy implements QueueStrategy {
    @Override public QueueEntry pickNext(List<QueueEntry> waiting) {
        if (waiting == null || waiting.isEmpty()) return null;
        // The manager keeps entries in waiting order, including re-queues after a missed call.
        return waiting.get(0);
    }
}
