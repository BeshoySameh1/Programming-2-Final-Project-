package com.careflow.manager;

import com.careflow.model.Priority;
import com.careflow.model.QueueEntry;
import java.util.List;

/**
 * Strategy implementation: chooses Emergency, Urgent, then Normal, preserving order within a group.
 * Pattern tag: Strategy (Behavioral) - Concrete Strategy
 */
public class PriorityStrategy implements QueueStrategy {
    @Override public QueueEntry pickNext(List<QueueEntry> waiting) {
        if (waiting == null || waiting.isEmpty()) return null;
        QueueEntry next = waiting.get(0);
        for (int i = 1; i < waiting.size(); i++) {
            QueueEntry candidate = waiting.get(i);
            // Keep the earlier queue position when priorities are equal.
            if (rank(candidate.getPriority()) < rank(next.getPriority())) next = candidate;
        }
        return next;
    }

    private int rank(Priority priority) {
        switch (priority) {
            case EMERGENCY: return 0;
            case URGENT: return 1;
            default: return 2;
        }
    }
}
