package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.InvalidOperationException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Priority;
import com.careflow.model.QueueEntry;
import com.careflow.model.state.CheckedInState;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the waiting list and tells observers when it changes.
 * Pattern tag: Strategy (Behavioral) - Context
 * Pattern tag: Observer (Behavioral) - Subject
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class QueueManager {
    private static final int MAX_MISSED_CALLS = 2;

    private final List<QueueEntry> queue;
    private final List<QueueObserver> observers = new ArrayList<>();
    private QueueStrategy strategy;
    private int nextToken = 1;

    public QueueManager() { this(new ArrayList<>(), new PriorityStrategy()); }

    public QueueManager(QueueStrategy strategy) {
        this(new ArrayList<>(), strategy);
    }

    /** Uses the provided queue list so persistence and the live manager share state. */
    public QueueManager(List<QueueEntry> queue) {
        this(queue, new PriorityStrategy());
    }

    public QueueManager(List<QueueEntry> queue, QueueStrategy strategy) {
        if (queue == null) throw new ValidationException("Queue list is required.");
        this.queue = queue;
        for (QueueEntry entry : queue) nextToken = Math.max(nextToken, entry.getToken() + 1);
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
                .collect(java.util.stream.Collectors.toList());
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

    public List<QueueEntry> getQueue() { return Collections.unmodifiableList(new ArrayList<>(queue)); }

    /** Current waiting entries, including a patient returned after a missed call. */
    public List<QueueEntry> getWaiting() { return getQueue(); }

    private void notifyObservers() {
        for (QueueObserver observer : Collections.unmodifiableList(new ArrayList<>(observers))) observer.queueUpdated();
    }
}
