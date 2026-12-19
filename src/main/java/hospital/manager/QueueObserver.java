package hospital.manager;

/** Receives a small notification when the waiting list changes. */
public interface QueueObserver {
    void queueUpdated();
}
