package com.careflow.data;

import com.careflow.manager.ActivityLog;
import com.careflow.model.Appointment;
import com.careflow.model.Department;
import com.careflow.model.Invoice;
import com.careflow.model.MedicalRecord;
import com.careflow.model.Medicine;
import com.careflow.model.Patient;
import com.careflow.model.Prescription;
import com.careflow.model.QueueEntry;
import com.careflow.model.User;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HospitalData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<User> users = new ArrayList<>();
    private final List<Patient> patients = new ArrayList<>();
    private final List<Department> departments = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<QueueEntry> queue = new ArrayList<>();
    private final List<MedicalRecord> records = new ArrayList<>();
    private final List<Prescription> prescriptions = new ArrayList<>();
    private final List<Medicine> medicines = new ArrayList<>();
    private final List<Invoice> invoices = new ArrayList<>();
    private final ActivityLog activity = new ActivityLog();
    private String queueRule = "PRIORITY";

    public List<User> getUsers() { return users; }
    public List<Patient> getPatients() { return patients; }
    public List<Department> getDepartments() { return departments; }
    public List<Appointment> getAppointments() { return appointments; }
    public List<QueueEntry> getQueue() { return queue; }
    public List<MedicalRecord> getRecords() { return records; }
    public List<Prescription> getPrescriptions() { return prescriptions; }
    public List<Medicine> getMedicines() { return medicines; }
    public List<Invoice> getInvoices() { return invoices; }
    public ActivityLog getActivity() { return activity; }
    public String getQueueRule() { return queueRule; }
    public void setQueueRule(String queueRule) { this.queueRule = queueRule; }
}
