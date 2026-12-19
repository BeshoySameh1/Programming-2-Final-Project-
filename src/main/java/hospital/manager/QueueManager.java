package hospital.manager;

import hospital.exception.InvalidOperationException;
import hospital.exception.ValidationException;
import hospital.model.Appointment;
import hospital.model.Doctor;
import hospital.model.Priority;
import hospital.model.QueueEntry;
import hospital.model.state.CheckedInState;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Manages the waiting list and tells observers when it changes. */
public class QueueManager {
    private static final int MAX_MISSED_CALLS = 2;

    private final List<QueueEntry> queue = new ArrayList<>();
    private final List<QueueObserver> observers = new ArrayList<>();
    private QueueStrategy strategy;
    private int nextToken = 1;

    public QueueManager() { this(new PriorityStrategy()); }

    public QueueManager(QueueStrategy strategy) {
        setStrategy(strategy);
    }

    public QueueEntry addToQueue(Appointment appointment, Priority priority) {
        if (appointment == null) throw new ValidationException("Appointment is required.");
        if (priority == null) throw new ValidationException("Queue priority is required.");
        if (!(appointment.getState() instanceof CheckedInState)) {
            throw new InvalidOperationException("Only a checked-in appointment can join the queue.");
        }
        for (QueueEntry entry : queue) {
            if (entry.getAppointment().getId().equals(appointment.getId())) {
                throw new InvalidOperationException("Appointment is already waiting in the queue.");
            }
        }

        QueueEntry entry = new QueueEntry(nextToken++, appointment, priority, LocalDateTime.now());
        queue.add(entry);
        notifyObservers();
        return entry;
    }

    /** Removes and returns the next waiting patient for this doctor's queue. */
    public QueueEntry callNext(Doctor doctor) {
        if (doctor == null) throw new ValidationException("A doctor is required.");
        List<QueueEntry> forDoctor = queue.stream()
                .filter(entry -> entry.getAppointment().getDoctor().getId().equals(doctor.getId()))
                .toList();
        QueueEntry next = strategy.pickNext(forDoctor);
        if (next == null) return null;
        queue.remove(next);
        notifyObservers();
        return next;
    }

    /** A first missed call puts the patient back in line; a second marks NO_SHOW. */
    public void noResponse(QueueEntry entry) {
        if (entry == null) throw new ValidationException("Queue entry is required.");
        if (!(entry.getAppointment().getState() instanceof CheckedInState)) {
            throw new InvalidOperationException("Only a checked-in patient can miss a call.");
        }

        entry.recordMissedCall();
        if (entry.getMissedCalls() >= MAX_MISSED_CALLS) {
            entry.getAppointment().markNoShow();
            queue.remove(entry);
        } else if (!queue.contains(entry)) {
            queue.add(entry);
        }
        notifyObservers();
    }

    public void remove(QueueEntry entry) {
        if (entry != null && queue.remove(entry)) notifyObservers();
    }

    public void setStrategy(QueueStrategy strategy) {
        if (strategy == null) throw new ValidationException("Queue strategy is required.");
        this.strategy = strategy;
    }

    public void addObserver(QueueObserver observer) {
        if (observer == null) throw new ValidationException("Queue observer is required.");
        if (!observers.contains(observer)) observers.add(observer);
    }

    public void removeObserver(QueueObserver observer) {
        observers.remove(observer);
    }

    public List<QueueEntry> getQueue() { return List.copyOf(queue); }

    private void notifyObservers() {
        for (QueueObserver observer : List.copyOf(observers)) observer.queueUpdated();
    }
}
