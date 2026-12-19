package hospital;

import static org.junit.jupiter.api.Assertions.*;

import hospital.exception.InvalidOperationException;
import hospital.exception.NotFoundException;
import hospital.model.Appointment;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.manager.AppointmentManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppointmentManagerTest {
    private AppointmentManager appointments;
    private Patient patient;
    private Doctor doctor;
    private LocalDate tomorrow;

    @BeforeEach void setUp() {
        appointments = new AppointmentManager();
        patient = new Patient("P-1", "Mona");
        doctor = new Doctor("D-1", "Dr Ahmed", 500);
        tomorrow = LocalDate.now().plusDays(1);
    }

    @Test void bookingStartsInBookedStateAndOccupiesItsSlot() {
        LocalDateTime time = tomorrow.atTime(10, 0);

        Appointment appointment = appointments.book(patient, doctor, time);

        assertEquals("APT-0001", appointment.getId());
        assertEquals("BOOKED", appointment.getStatus());
        assertFalse(appointments.getFreeSlots(doctor, tomorrow).contains(LocalTime.of(10, 0)));
    }

    @Test void overlappingBookingIsRejected() {
        appointments.book(patient, doctor, tomorrow.atTime(10, 0));

        assertThrows(InvalidOperationException.class,
                () -> appointments.book(patient, doctor, tomorrow.atTime(10, 0)));
    }

    @Test void timeOutsideWorkingHoursIsRejected() {
        assertThrows(InvalidOperationException.class,
                () -> appointments.book(patient, doctor, tomorrow.atTime(8, 30)));
    }

    @Test void inactiveDoctorCannotTakeAnAppointment() {
        doctor.setActive(false);

        assertThrows(InvalidOperationException.class,
                () -> appointments.book(patient, doctor, tomorrow.atTime(10, 0)));
        assertTrue(appointments.getFreeSlots(doctor, tomorrow).isEmpty());
    }

    @Test void cancellingMakesTheSlotFreeAgain() {
        Appointment appointment = appointments.book(patient, doctor, tomorrow.atTime(10, 0));

        appointments.cancel(appointment.getId());

        assertEquals("CANCELLED", appointment.getStatus());
        assertTrue(appointments.getFreeSlots(doctor, tomorrow).contains(LocalTime.of(10, 0)));
    }

    @Test void rescheduleMovesABookedAppointmentToAnAvailableSlot() {
        Appointment appointment = appointments.book(patient, doctor, tomorrow.atTime(10, 0));

        appointments.reschedule(appointment.getId(), tomorrow.atTime(11, 0));

        assertEquals(tomorrow.atTime(11, 0), appointment.getDateTime());
        assertTrue(appointments.getFreeSlots(doctor, tomorrow).contains(LocalTime.of(10, 0)));
        assertFalse(appointments.getFreeSlots(doctor, tomorrow).contains(LocalTime.of(11, 0)));
    }

    @Test void reschedulingAfterCheckInIsRejected() {
        Appointment appointment = appointments.book(patient, doctor, tomorrow.atTime(10, 0));
        appointment.checkIn();

        assertThrows(InvalidOperationException.class,
                () -> appointments.reschedule(appointment.getId(), tomorrow.atTime(11, 0)));
    }

    @Test void unknownAppointmentIdIsReported() {
        assertThrows(NotFoundException.class, () -> appointments.cancel("missing"));
    }
}
