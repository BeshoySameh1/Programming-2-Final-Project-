package com.careflow;

import static org.junit.jupiter.api.Assertions.*;

import com.careflow.exception.InvalidOperationException;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Patient;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AppointmentStateTest {
    private Appointment appointment() {
        return new Appointment("A-1", new Patient("P-1", "Mona"),
                new Doctor("D-1", "Dr Ahmed", 500), LocalDateTime.now().plusDays(1));
    }

    @Test void appointmentFollowsTheVisitStates() {
        Appointment appointment = appointment();

        appointment.checkIn();
        assertEquals("CHECKED_IN", appointment.getStatus());
        appointment.start();
        assertEquals("IN_PROGRESS", appointment.getStatus());
        appointment.complete();
        assertEquals("COMPLETED", appointment.getStatus());
    }

    @Test void completedAppointmentCannotBeCancelled() {
        Appointment appointment = appointment();
        appointment.checkIn();
        appointment.start();
        appointment.complete();

        InvalidOperationException error = assertThrows(InvalidOperationException.class, appointment::cancel);

        assertEquals("Cannot cancel a COMPLETED appointment.", error.getMessage());
    }

    @Test void bookedAppointmentCanBeCancelled() {
        Appointment appointment = appointment();

        appointment.cancel();

        assertEquals("CANCELLED", appointment.getStatus());
    }
}
