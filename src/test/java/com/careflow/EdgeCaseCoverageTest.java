package com.careflow;

import static org.junit.jupiter.api.Assertions.*;

import com.careflow.data.FileManager;
import com.careflow.data.HospitalData;
import com.careflow.data.SampleData;
import com.careflow.exception.DataException;
import com.careflow.exception.InvalidOperationException;
import com.careflow.exception.ValidationException;
import com.careflow.facade.HospitalManagementFacade;
import com.careflow.manager.AppointmentManager;
import com.careflow.manager.BillingManager;
import com.careflow.manager.FifoStrategy;
import com.careflow.manager.PharmacyManager;
import com.careflow.manager.QueueManager;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Invoice;
import com.careflow.model.Medicine;
import com.careflow.model.Patient;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionBuilder;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.Priority;
import com.careflow.model.QueueEntry;
import java.nio.file.Path;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EdgeCaseCoverageTest {
    @TempDir Path temp;

    @Test void lastFullSlotFitsAtShiftEndAndNextBoundaryDoesNot() {
        Doctor doctor = new Doctor("D-1", "Dr Test", 300);
        doctor.setStartTime(LocalTime.of(9, 0));
        doctor.setEndTime(LocalTime.of(10, 0));
        doctor.setSlotMinutes(30);
        AppointmentManager manager = new AppointmentManager();
        LocalDate day = LocalDate.now().plusDays(2);

        assertTrue(doctor.isWorkingAt(day.atTime(9, 30)));
        assertTrue(doctor.isWorkingAt(day.atTime(9, 0)));
        assertFalse(doctor.isWorkingAt(day.atTime(10, 0)));
        manager.book(new Patient("P-0", "Ali"), doctor, day.atTime(9, 0));
        manager.book(new Patient("P-1", "Mona"), doctor, day.atTime(9, 30));
        assertThrows(InvalidOperationException.class,
                () -> manager.book(new Patient("P-2", "Omar"), doctor, day.atTime(10, 0)));
    }

    @Test void adjacentAppointmentSlotsDoNotOverlap() {
        Doctor doctor = new Doctor("D-1", "Dr Test", 300);
        AppointmentManager manager = new AppointmentManager();
        LocalDate day = LocalDate.now().plusDays(2);

        manager.book(new Patient("P-1", "Mona"), doctor, day.atTime(10, 0));
        Appointment next = manager.book(new Patient("P-2", "Omar"), doctor, day.atTime(10, 30));

        assertEquals(2, manager.getAll().size());
        assertEquals("BOOKED", next.getStatus());
    }

    @Test void completedAppointmentCannotBeCancelledOrRescheduled() {
        Doctor doctor = new Doctor("D-1", "Dr Test", 300);
        AppointmentManager manager = new AppointmentManager();
        LocalDate day = LocalDate.now().plusDays(2);
        Appointment appointment = manager.book(new Patient("P-1", "Mona"), doctor, day.atTime(10, 0));
        appointment.checkIn();
        appointment.start();
        appointment.complete();

        assertThrows(InvalidOperationException.class, () -> manager.cancel(appointment.getId()));
        assertThrows(InvalidOperationException.class,
                () -> manager.reschedule(appointment.getId(), day.atTime(11, 0)));
        assertEquals("COMPLETED", appointment.getStatus());
        assertEquals(day.atTime(10, 0), appointment.getDateTime());
    }

    @Test void emptyQueueAndUnknownDoctorReturnNoAppointment() {
        QueueManager queue = new QueueManager(new FifoStrategy());
        assertNull(queue.callNext(new Doctor("D-1", "Dr Test", 300)));
        assertTrue(queue.getWaiting().isEmpty());
    }

    @Test void duplicateAppointmentCannotEnterQueueTwice() {
        Doctor doctor = new Doctor("D-1", "Dr Test", 300);
        Appointment appointment = new Appointment("A-1", new Patient("P-1", "Mona"), doctor,
                LocalDateTime.now().plusDays(1));
        appointment.checkIn();
        QueueManager queue = new QueueManager();
        queue.addToQueue(appointment, Priority.NORMAL);

        assertThrows(InvalidOperationException.class, () -> queue.addToQueue(appointment, Priority.URGENT));
        assertEquals(1, queue.getWaiting().size());
    }

    @Test void emptyInvoiceHasZeroBalanceAndRejectsPositivePayment() {
        Appointment appointment = new Appointment("A-1", new Patient("P-1", "Mona"),
                new Doctor("D-1", "Dr Test", 300));
        Invoice invoice = new Invoice("INV-1", appointment);
        BillingManager billing = new BillingManager(new ArrayList<>(java.util.Collections.singletonList(invoice)));

        assertEquals(0, invoice.getTotal());
        assertEquals(0, invoice.getBalance());
        assertThrows(ValidationException.class, () -> billing.recordPayment(invoice, 1, "Cash"));
        assertTrue(invoice.getPayments().isEmpty());
    }

    @Test void detachedOrUnknownMedicineCannotBeDispensedAgainstInventory() {
        Medicine stocked = new Medicine("M-1", "Bandage", 2, 10, 2);
        Medicine detached = new Medicine("M-1", "Bandage", 2, 100, 2);
        Prescription prescription = new PrescriptionBuilder()
                .setId("RX-1")
                .setAppointment(new Appointment("A-1", new Patient("P-1", "Mona"),
                        new Doctor("D-1", "Dr Test", 300)))
                .addItem(new PrescriptionItem(detached, "1", "daily", 2, 2))
                .build();
        PharmacyManager pharmacy = new PharmacyManager(new ArrayList<>(java.util.Collections.singletonList(stocked)));

        assertThrows(ValidationException.class, () -> pharmacy.dispense(prescription, new int[] {1}));
        assertEquals(10, stocked.getStock());
        assertEquals(100, detached.getStock());
        assertEquals(0, prescription.getItems().get(0).getDispensed());
    }

    @Test void dispensingSaveFailureRollsBackStockPrescriptionAndInvoiceTogether() {
        HospitalData data = SampleData.create();
        Patient patient = new Patient("P-1", "Mona");
        Doctor doctor = (Doctor) data.getUsers().stream()
                .filter(user -> user.getId().equals("D-001")).findFirst().get();
        Medicine medicine = data.getMedicines().get(0);
        Appointment appointment = new Appointment("A-1", patient, doctor, LocalDateTime.now().plusDays(1));
        Prescription prescription = new PrescriptionBuilder()
                .setId("RX-1").setAppointment(appointment)
                .addItem(new PrescriptionItem(medicine, "500mg", "daily", 2, 2)).build();
        data.getPatients().add(patient);
        data.getAppointments().add(appointment);
        data.getPrescriptions().add(prescription);
        int originalStock = medicine.getStock();
        FileManager<HospitalData> failingStore = new FileManager<HospitalData>(temp.resolve("fail.dat"), HospitalData.class) {
            @Override public void save(HospitalData value) { throw new DataException("disk failure"); }
        };
        HospitalManagementFacade facade = new HospitalManagementFacade(failingStore, data);
        facade.login("pharmacist", "pharma123");

        assertThrows(DataException.class, () -> facade.dispense("RX-1", new int[] {2}));

        assertEquals(originalStock, facade.getPharmacyManager().findById("M-001").getStock());
        assertEquals(com.careflow.model.PrescriptionStatus.PENDING,
                facade.getRecordManager().findPrescription("RX-1").getStatus());
        assertTrue(facade.getBillingManager().getAll().isEmpty());
    }

    @Test void emptySearchResultsAndEmptyDataCollectionsStayEmpty() {
        com.careflow.manager.PatientManager patients = new com.careflow.manager.PatientManager(new ArrayList<>());
        com.careflow.manager.PharmacyManager pharmacy = new com.careflow.manager.PharmacyManager();

        assertTrue(patients.search("nobody").isEmpty());
        assertTrue(patients.search(null).isEmpty());
        assertTrue(pharmacy.search("unavailable").isEmpty());
        assertTrue(pharmacy.getLowStock().isEmpty());
    }

    @Test void repositoryWriteFailureDoesNotPublishAnInMemoryEntity() throws Exception {
        Path blocked = temp.resolve("repository.dat");
        Files.createDirectory(blocked);
        PatientRepository repository = new PatientRepository(blocked);

        assertThrows(com.careflow.exception.DataException.class,
                () -> repository.save(new Patient("P-1", "Mona")));
        assertTrue(repository.findAll().isEmpty());
        assertTrue(Files.isDirectory(blocked));
    }

    private static final class PatientRepository extends com.careflow.repository.FileGenericRepository<Patient, String> {
        PatientRepository(Path file) { super(file); }
    }

    @Test void serializedFacadeOperationsRemainUniqueUnderConcurrentCalls() throws Exception {
        HospitalManagementFacade facade = new HospitalManagementFacade(
                new FileManager<>(temp.resolve("concurrent.dat"), HospitalData.class), SampleData.create());
        facade.login("admin", "admin123");
        java.util.concurrent.ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Patient>> tasks = new ArrayList<>();
            for (int i = 0; i < 24; i++) {
                final int n = i;
                tasks.add(() -> facade.registerPatient("Patient " + (char) ('A' + n), String.format("010%08d", n),
                        "F", "Alexandria", LocalDate.now().minusYears(30), "Contact", "01112345678"));
            }
            List<java.util.concurrent.Future<Patient>> results = executor.invokeAll(tasks);
            List<String> ids = new ArrayList<>();
            for (java.util.concurrent.Future<Patient> result : results) ids.add(result.get().getId());
            assertEquals(24, facade.getPatientManager().count());
            assertEquals(24, ids.stream().distinct().count());
            assertEquals(24, facade.getPatientManager().getAll().stream().map(Patient::getId).distinct().count());
        } finally {
            executor.shutdownNow();
        }
    }
}
