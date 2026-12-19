package hospital.manager;

import hospital.model.QueueEntry;
import java.util.List;

/** Chooses one waiting patient without changing the waiting list. */
public interface QueueStrategy {
    QueueEntry pickNext(List<QueueEntry> waiting);
}
