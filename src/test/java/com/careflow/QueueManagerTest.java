package com.careflow;

import static org.junit.jupiter.api.Assertions.*;

import com.careflow.exception.InvalidOperationException;
import com.careflow.manager.FifoStrategy;
import com.careflow.manager.PriorityStrategy;
import com.careflow.manager.QueueManager;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Patient;
import com.careflow.model.Priority;
import com.careflow.model.QueueEntry;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class QueueManagerTest {
    private final Doctor doctor = new Doctor("D-1", "Dr Ahmed", 500);

    private Appointment checkedIn(String id) {
        Appointment appointment = new Appointment(id, new Patient("P-" + id, "Patient " + id), doctor,
                LocalDateTime.now().plusDays(1));
        appointment.checkIn();
        return appointment;
    }

    @Test void priorityStrategyCallsEmergencyThenUrgentThenNormal() {
        QueueManager queue = new QueueManager(new PriorityStrategy());
        queue.addToQueue(checkedIn("1"), Priority.NORMAL);
        queue.addToQueue(checkedIn("2"), Priority.EMERGENCY);
        queue.addToQueue(checkedIn("3"), Priority.URGENT);

        assertEquals("2", queue.callNext(doctor).getAppointment().getId());
        assertEquals("3", queue.callNext(doctor).getAppointment().getId());
        assertEquals("1", queue.callNext(doctor).getAppointment().getId());
        assertNull(queue.callNext(doctor));
    }

    @Test void fifoStrategyCallsTheOldestEntryFirst() {
        QueueManager queue = new QueueManager(new FifoStrategy());
        queue.addToQueue(checkedIn("1"), Priority.NORMAL);
        queue.addToQueue(checkedIn("2"), Priority.EMERGENCY);

        assertEquals("1", queue.callNext(doctor).getAppointment().getId());
    }

    @Test void noResponseTwiceMarksNoShowAndRemovesEntry() {
        QueueManager queue = new QueueManager();
        Appointment appointment = checkedIn("1");
        queue.addToQueue(appointment, Priority.NORMAL);

        QueueEntry firstCall = queue.callNext(doctor);
        queue.noResponse(firstCall);
        assertEquals(1, firstCall.getMissedCalls());
        assertEquals(1, queue.getQueue().size());

        QueueEntry secondCall = queue.callNext(doctor);
        queue.noResponse(secondCall);
        assertEquals("NO_SHOW", appointment.getStatus());
        assertTrue(queue.getQueue().isEmpty());
    }

    @Test void firstMissedCallGoesBehindPatientsAlreadyWaiting() {
        QueueManager queue = new QueueManager(new FifoStrategy());
        Appointment first = checkedIn("1");
        Appointment next = checkedIn("2");
        queue.addToQueue(first, Priority.NORMAL);
        queue.addToQueue(next, Priority.NORMAL);

        QueueEntry firstCall = queue.callNext(doctor);
        queue.noResponse(firstCall);

        assertEquals("2", queue.callNext(doctor).getAppointment().getId());
    }

    @Test void queueChangesNotifyObservers() {
        QueueManager queue = new QueueManager();
        AtomicInteger updates = new AtomicInteger();
        queue.addObserver(updates::incrementAndGet);

        queue.addToQueue(checkedIn("1"), Priority.NORMAL);
        queue.callNext(doctor);

        assertEquals(2, updates.get());
    }

    @Test void onlyCheckedInAppointmentsCanJoinTheQueue() {
        QueueManager queue = new QueueManager();
        Appointment booked = new Appointment("A-1", new Patient("P-1", "Mona"), doctor,
                LocalDateTime.now().plusDays(1));

        assertThrows(InvalidOperationException.class, () -> queue.addToQueue(booked, Priority.NORMAL));
    }

    @Test void patientsForOtherDoctorsStayInTheirOwnQueue() {
        QueueManager queue = new QueueManager();
        Doctor otherDoctor = new Doctor("D-2", "Dr Sara", 400);
        queue.addToQueue(checkedIn("1"), Priority.EMERGENCY);
        Appointment otherPatient = new Appointment("A-2", new Patient("P-2", "Omar"), otherDoctor,
                LocalDateTime.now().plusDays(1));
        otherPatient.checkIn();
        queue.addToQueue(otherPatient, Priority.NORMAL);

        assertEquals("1", queue.callNext(doctor).getAppointment().getId());
        assertEquals("A-2", queue.callNext(otherDoctor).getAppointment().getId());
    }
}
