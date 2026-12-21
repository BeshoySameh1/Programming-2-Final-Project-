package com.careflow.manager;

import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Invoice;
import com.careflow.model.Medicine;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class ReportManager {
    private final PatientManager patients;
    private final AppointmentManager appointments;
    private final QueueManager queue;
    private final BillingManager billing;
    private final PharmacyManager pharmacy;
    private final DoctorManager doctors;

    public ReportManager(PatientManager patients, AppointmentManager appointments, QueueManager queue,
                         BillingManager billing, PharmacyManager pharmacy, DoctorManager doctors) {
        this.patients = patients;
        this.appointments = appointments;
        this.queue = queue;
        this.billing = billing;
        this.pharmacy = pharmacy;
        this.doctors = doctors;
    }

    public DashboardStats getDashboard(LocalDate day) {
        int total = 0, completed = 0, cancelled = 0, noShow = 0;
        for (Appointment a : appointments.getAll()) {
            if (!a.getDateTime().toLocalDate().equals(day)) continue;
            total++;
            switch (a.getStatus()) {
                case "COMPLETED": completed++; break;
                case "CANCELLED": cancelled++; break;
                case "NO_SHOW":   noShow++;    break;
                default:          break;
            }
        }
        List<Invoice> unpaid = billing.getUnpaid();
        double outstanding = 0;
        for (Invoice i : unpaid) outstanding += i.getBalance();
        return new DashboardStats(patients.count(), total, queue.getWaiting().size(), completed, cancelled, noShow,
                billing.getRevenue(day, day), pharmacy.getLowStock().size(), unpaid.size(), round(outstanding));
    }

    public List<Appointment> getSchedule(LocalDate day) {
        List<Appointment> out = new ArrayList<>();
        for (Appointment a : appointments.getAll()) if (a.getDateTime().toLocalDate().equals(day)) out.add(a);
        out.sort((x, y) -> x.getDateTime().compareTo(y.getDateTime()));
        return out;
    }

    public Map<LocalDate, int[]> getWeeklyAppointments(LocalDate endDay) {
        Map<LocalDate, int[]> days = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) days.put(endDay.minusDays(i), new int[2]);
        for (Appointment a : appointments.getAll()) {
            int[] counts = days.get(a.getDateTime().toLocalDate());
            if (counts == null) continue;
            counts[0]++;
            if ("COMPLETED".equals(a.getStatus())) counts[1]++;
        }
        return days;
    }

    public Map<String, Integer> getAppointmentsByStatus(LocalDate from, LocalDate to) {
        checkRange(from, to);
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String s : new String[] {"BOOKED", "CHECKED_IN", "IN_PROGRESS", "COMPLETED", "CANCELLED", "NO_SHOW"}) out.put(s, 0);
        for (Appointment a : appointments.getAll()) {
            LocalDate d = a.getDateTime().toLocalDate();
            if (!d.isBefore(from) && !d.isAfter(to)) out.merge(a.getStatus(), 1, Integer::sum);
        }
        return out;
    }

    public Map<String, Integer> getAppointmentsPerDoctor(LocalDate from, LocalDate to) {
        checkRange(from, to);
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Doctor d : doctors.getDoctors()) out.put(d.getName(), 0);
        for (Appointment a : appointments.getAll()) {
            LocalDate d = a.getDateTime().toLocalDate();
            if (!d.isBefore(from) && !d.isAfter(to)) out.merge(a.getDoctor().getName(), 1, Integer::sum);
        }
        return out;
    }

    public double getRevenue(LocalDate from, LocalDate to) { return billing.getRevenue(from, to); }

    public List<Medicine> getLowStock() { return pharmacy.getLowStock(); }

    private static void checkRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) throw new ValidationException("Invalid date range.");
    }

    private static double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
