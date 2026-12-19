package hospital.manager;

import hospital.model.QueueEntry;
import java.util.List;

/** Calls patients in the order they checked in. */
public class FifoStrategy implements QueueStrategy {
    @Override public QueueEntry pickNext(List<QueueEntry> waiting) {
        if (waiting == null || waiting.isEmpty()) return null;
        // The manager keeps entries in waiting order, including re-queues after a missed call.
        return waiting.get(0);
    }
}
