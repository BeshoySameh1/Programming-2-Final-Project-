package com.careflow.facade;

import com.careflow.data.FileManager;
import com.careflow.data.HospitalData;
import com.careflow.data.Snapshot;
import com.careflow.exception.DataException;
import com.careflow.exception.HospitalException;
import com.careflow.exception.NotFoundException;
import com.careflow.exception.ValidationException;
import com.careflow.manager.AppointmentManager;
import com.careflow.manager.BillingManager;
import com.careflow.manager.DoctorManager;
import com.careflow.manager.FifoStrategy;
import com.careflow.manager.PatientManager;
import com.careflow.manager.PharmacyManager;
import com.careflow.manager.PharmacyLowStockObserver;
import com.careflow.manager.PriorityStrategy;
import com.careflow.manager.QueueManager;
import com.careflow.manager.QueueObserver;
import com.careflow.manager.QueueStrategy;
import com.careflow.manager.RecordManager;
import com.careflow.manager.ReportManager;
import com.careflow.manager.UserManager;
import com.careflow.model.Appointment;
import com.careflow.model.Department;
import com.careflow.model.Doctor;
import com.careflow.model.Invoice;
import com.careflow.model.InvoiceItem;
import com.careflow.model.MedicalRecord;
import com.careflow.model.Patient;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionBuilder;
import com.careflow.model.Priority;
import com.careflow.model.QueueEntry;
import com.careflow.model.Role;
import com.careflow.model.User;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Pattern tag: Facade (Structural) - Facade (base, runs every operation as one undoable unit)
 * Pattern tag: Memento (Behavioral) - Caretaker (takes and restores Snapshot)
 */
public class HospitalFacade {
    private final FileManager<HospitalData> store;
    private final List<QueueObserver> queueObservers = new ArrayList<>();
    private final List<PharmacyLowStockObserver> pharmacyObservers = new ArrayList<>();
    private HospitalData data;

    private UserManager users;
    private PatientManager patients;
    private DoctorManager doctors;
    private AppointmentManager appointments;
    private QueueManager queue;
    private RecordManager records;
    private PharmacyManager pharmacy;
    private BillingManager billing;
    private ReportManager reports;

    public HospitalFacade(FileManager<HospitalData> store, HospitalData data) {
        this.store = store;
        this.data = data;
        wire();
    }

    public UserManager getUserManager() { return users; }
    public PatientManager getPatientManager() { return patients; }
    public DoctorManager getDoctorManager() { return doctors; }
    public AppointmentManager getAppointmentManager() { return appointments; }
    public QueueManager getQueueManager() { return queue; }
    public RecordManager getRecordManager() { return records; }
    public PharmacyManager getPharmacyManager() { return pharmacy; }
    public BillingManager getBillingManager() { return billing; }
    public ReportManager getReportManager() { return reports; }
    public List<com.careflow.manager.ActivityLog.Entry> getRecentActivity(int count) { return data.getActivity().getRecent(count); }

    public void addQueueObserver(QueueObserver o) {
        queueObservers.add(o);
        queue.addObserver(o);
    }

    public void addPharmacyLowStockObserver(PharmacyLowStockObserver observer) {
        if (observer == null) throw new ValidationException("Pharmacy observer is required.");
        if (!pharmacyObservers.contains(observer)) pharmacyObservers.add(observer);
        pharmacy.addLowStockObserver(observer);
    }

    public User login(String username, String password) { return users.login(username, password); }
    public void logout() { users.logout(); }
    public User getCurrentUser() { return users.getCurrentUser(); }
    public void checkAccess(String screen) { users.checkAccess(screen); }

    public Patient registerPatient(String name, String phone, String gender, String address, LocalDate dob,
                                   String emergencyName, String emergencyPhone) {
        users.checkRole(Role.ADMIN, Role.RECEPTIONIST);
        return perform(() -> {
            Patient p = patients.register(name, phone, gender, address, dob, emergencyName, emergencyPhone);
            log("New patient registered: " + p.getName());
            return p;
        });
    }

    public void updatePatient(Patient p) {
        users.checkRole(Role.ADMIN, Role.RECEPTIONIST);
        perform(() -> { patients.updatePatient(p); log("Patient updated: " + p.getName()); return null; });
    }

    public User createUser(Role role, String name, String username, String password) {
        users.checkRole(Role.ADMIN);
        return perform(() -> {
            User u = users.createUser(role, name, username, password);
            log("User account created: " + u.getName() + " (" + role.getDisplayName() + ")");
            return u;
        });
    }

    public void setUserActive(String userId, boolean active) {
        users.checkRole(Role.ADMIN);
        perform(() -> { users.setActive(userId, active); return null; });
    }

    public Department addDepartment(String name) {
        users.checkRole(Role.ADMIN);
        return perform(() -> doctors.addDepartment(name));
    }

    public Doctor addDoctor(String name, String phone, String username, String password, Department department,
                            String specialty, double fee, LocalTime start, LocalTime end, int slotMinutes) {
        users.checkRole(Role.ADMIN);
        return perform(() -> {
            Doctor d = doctors.addDoctor(name, phone, username, password, department, specialty, fee, start, end, slotMinutes);
            log("Doctor added: " + d.getName());
            return d;
        });
    }

    public void updateDoctor(Doctor d) {
        users.checkRole(Role.ADMIN);
        perform(() -> { doctors.updateDoctor(d); return null; });
    }

    public void setDoctorActive(String doctorId, boolean active) {
        users.checkRole(Role.ADMIN);
        perform(() -> {
            if (active) doctors.activateDoctor(doctorId); else doctors.deactivateDoctor(doctorId);
            return null;
        });
    }

    public void setQueueRule(String rule) {
        users.checkRole(Role.ADMIN);
        strategyFor(rule);
        perform(() -> { data.setQueueRule(rule.toUpperCase()); queue.setStrategy(strategyFor(rule)); return null; });
    }

    public Appointment bookAppointment(Patient patient, Doctor doctor, LocalDateTime time) {
        users.checkRole(Role.ADMIN, Role.RECEPTIONIST);
        return perform(() -> {
            if (patient == null) throw new ValidationException("A patient is required.");
            Patient registeredPatient = patients.getById(patient.getId());
            if (!registeredPatient.isActive()) throw new ValidationException("An inactive patient cannot book an appointment.");
            if (doctor == null) throw new ValidationException("A doctor is required.");
            Doctor registeredDoctor = doctors.getDoctor(doctor.getId());
            Appointment a = appointments.book(registeredPatient, registeredDoctor, time);
            log("Appointment booked: " + patient.getName() + " with " + doctor.getName());
            return a;
        });
    }

    public void cancelAppointment(String appointmentId) {
        users.checkRole(Role.ADMIN, Role.RECEPTIONIST);
        perform(() -> { appointments.cancel(appointmentId); log("Appointment cancelled: " + appointmentId); return null; });
    }

    public void rescheduleAppointment(String appointmentId, LocalDateTime newTime) {
        users.checkRole(Role.ADMIN, Role.RECEPTIONIST);
        perform(() -> { appointments.reschedule(appointmentId, newTime); log("Appointment rescheduled: " + appointmentId); return null; });
    }

    public QueueEntry checkIn(String appointmentId, Priority priority) {
        users.checkRole(Role.ADMIN, Role.RECEPTIONIST);
        return perform(() -> {
            Appointment a = requireAppointment(appointmentId);
            a.checkIn();
            QueueEntry e = queue.addToQueue(a, priority);
            log("Patient checked in: " + a.getPatient().getName());
            return e;
        });
    }

    public QueueEntry callNext(Doctor doctor) {
        users.checkRole(Role.ADMIN, Role.DOCTOR);
        return perform(() -> queue.callNext(doctor));
    }

    /** Starts the consultation after the called patient has answered. */
    public void startConsultation(String appointmentId) {
        users.checkRole(Role.ADMIN, Role.DOCTOR);
        perform(() -> {
            requireAppointment(appointmentId).start();
            return null;
        });
    }

    public void noResponse(QueueEntry entry) {
        users.checkRole(Role.ADMIN, Role.DOCTOR);
        perform(() -> { queue.noResponse(entry); return null; });
    }

    public Invoice completeConsultation(String appointmentId, MedicalRecord record, PrescriptionBuilder builder) {
        users.checkRole(Role.ADMIN, Role.DOCTOR);
        return perform(() -> {
            Appointment a = requireAppointment(appointmentId);
            if (record == null) throw new ValidationException("The medical record is missing.");
            if (!record.getAppointment().getId().equals(a.getId()))
                throw new ValidationException("The record belongs to a different appointment.");
            a.complete();
            records.addRecord(record);
            if (builder != null && builder.hasItems()) {
                Prescription rx = builder.setId(records.nextPrescriptionId()).setAppointment(a).build();
                records.addPrescription(rx);
            }
            Invoice invoice = billing.createInvoice(a);
            log("Consultation completed: " + a.getPatient().getName());
            return invoice;
        });
    }

    public Invoice dispense(String prescriptionId, int[] quantities) {
        users.checkRole(Role.ADMIN, Role.PHARMACIST);
        return perform(() -> {
            Prescription rx = records.findPrescription(prescriptionId);
            if (rx == null) throw new NotFoundException("Prescription " + prescriptionId + " does not exist.");
            List<InvoiceItem> items = pharmacy.dispense(rx, quantities);
            Invoice invoice = billing.addItems(rx.getAppointment(), items);
            log("Prescription dispensed: " + rx.getId());
            return invoice;
        });
    }

    public void addStock(String medicineId, int quantity) {
        users.checkRole(Role.ADMIN, Role.PHARMACIST);
        perform(() -> { pharmacy.addStock(medicineId, quantity); log("Stock added: " + medicineId + " x" + quantity); return null; });
    }

    public void applyDiscount(String invoiceId, double percent) {
        users.checkRole(Role.ADMIN, Role.ACCOUNTANT);
        perform(() -> { billing.applyDiscount(requireInvoice(invoiceId), percent); return null; });
    }

    public void recordPayment(String invoiceId, double amount, String method) {
        users.checkRole(Role.ADMIN, Role.ACCOUNTANT);
        perform(() -> {
            billing.recordPayment(requireInvoice(invoiceId), amount, method);
            log("Payment received: EGP " + amount + " for " + invoiceId);
            return null;
        });
    }

    public synchronized <T> T perform(Supplier<T> operation) {
        Snapshot<HospitalData> before = Snapshot.take(data, HospitalData.class);
        String sessionUser = users.getCurrentUser() == null ? null : users.getCurrentUser().getId();
        try {
            T result = operation.get();
            store.save(data);
            return result;
        } catch (DataException e) {
            rollback(before, sessionUser);
            throw new DataException(e.getMessage() + " Your change was not applied.", e);
        } catch (HospitalException e) {
            rollback(before, sessionUser);
            throw e;
        } catch (RuntimeException e) {
            rollback(before, sessionUser);
            throw new HospitalException("The operation failed and was undone: " + e.getMessage(), e);
        }
    }

    private void rollback(Snapshot<HospitalData> before, String sessionUser) {
        data = before.restore();
        wire();
        users.restoreSession(sessionUser);
        for (QueueObserver o : queueObservers) o.queueUpdated();
    }

    private void wire() {
        users = new UserManager(data.getUsers());
        patients = new PatientManager(data.getPatients());
        doctors = new DoctorManager(users, data.getDepartments());
        appointments = new AppointmentManager(data.getAppointments());
        queue = new QueueManager(data.getQueue());
        queue.setStrategy(strategyFor(data.getQueueRule()));
        for (QueueObserver o : queueObservers) queue.addObserver(o);
        records = new RecordManager(data.getRecords(), data.getPrescriptions());
        pharmacy = new PharmacyManager(data.getMedicines());
        for (PharmacyLowStockObserver observer : pharmacyObservers) pharmacy.addLowStockObserver(observer);
        billing = new BillingManager(data.getInvoices());
        reports = new ReportManager(patients, appointments, queue, billing, pharmacy, doctors);
    }

    private static QueueStrategy strategyFor(String rule) {
        if (rule != null && rule.equalsIgnoreCase("FIFO")) return new FifoStrategy();
        if (rule != null && rule.equalsIgnoreCase("PRIORITY")) return new PriorityStrategy();
        throw new ValidationException("Unknown queue rule: " + rule + " (use PRIORITY or FIFO).");
    }

    private Appointment requireAppointment(String id) {
        Appointment a = appointments.findById(id);
        if (a == null) throw new NotFoundException("Appointment " + id + " does not exist.");
        return a;
    }

    private Invoice requireInvoice(String id) {
        Invoice i = billing.findById(id);
        if (i == null) throw new NotFoundException("Invoice " + id + " does not exist.");
        return i;
    }

    private void log(String text) { data.getActivity().record(text); }
}
