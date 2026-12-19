# Member 2: Appointments and Queue

## What this part does

`AppointmentManager` books, cancels, and reschedules appointments. It requires patient and doctor objects, then checks that the doctor is active and working at that time, the time is in the future, and no other appointment overlaps the slot.

Each appointment starts as `BOOKED`. Checking in moves it to `CHECKED_IN`; the doctor can then start and complete the visit. A booked appointment can be cancelled or rescheduled. A checked-in appointment can be cancelled or marked as a no-show. Other actions raise `InvalidOperationException`, so an appointment cannot, for example, be cancelled after it is completed.

`QueueManager` adds checked-in appointments to the waiting list. Every entry receives a token. The default rule calls Emergency, then Urgent, then Normal patients, preserving waiting-list order within each priority. The manager can switch to FIFO, which calls entries in waiting-list order. Only patients waiting for the requested doctor are considered.

If a patient does not respond, the manager records the missed call and puts them at the back of the waiting list once. After the second missed call, it marks the appointment `NO_SHOW` and removes the entry.

## Design patterns

- **State:** `Appointment` delegates actions to its current `AppointmentState`. Each concrete state allows only its valid actions. This keeps state rules out of the appointment manager and UI.
- **Observer:** `QueueManager` notifies registered `QueueObserver` objects when the waiting list changes. Screens can refresh by implementing this small interface without being imported by the manager.
- **Strategy:** `QueueManager` asks a `QueueStrategy` to choose the next entry. `PriorityStrategy` and `FifoStrategy` implement different ordering rules and can be exchanged with `setStrategy`.

## SOLID examples

- **Single responsibility:** `AppointmentManager` handles appointment slots; `QueueManager` handles the waiting list; each appointment state handles that state's allowed actions.
- **Open/closed:** A new queue ordering rule can be added as a `QueueStrategy` without changing `QueueManager`.
- **Liskov substitution:** Either queue strategy can be passed wherever `QueueStrategy` is expected.
- **Interface segregation:** Queue screens only need the single `queueUpdated()` observer method.
- **Dependency inversion:** `QueueManager` depends on the `QueueStrategy` and `QueueObserver` interfaces rather than GUI classes.

## Errors and tests

Invalid values such as a missing patient or doctor raise `ValidationException`. A time outside working hours, a taken slot, or an invalid state change raises `InvalidOperationException`. Looking up an unknown appointment raises `NotFoundException`.

JUnit tests cover booking and free slots, conflicts, working hours, inactive doctors, cancellation and rescheduling, allowed and rejected state changes, both queue strategies, per-doctor queues, observer notifications, re-queue order, and the two-missed-calls rule.

## Current integration limits

The UI is still a prototype and does not call these managers yet. The shared `Patient` and `Doctor` classes are minimal. Until the complete doctor schedule model is merged, the default schedule is 9:00–17:00 every day with 30-minute slots.
