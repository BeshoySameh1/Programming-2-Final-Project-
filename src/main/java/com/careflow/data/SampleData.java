package com.careflow.data;

import com.careflow.model.Department;
import com.careflow.model.Doctor;
import com.careflow.model.Medicine;
import com.careflow.model.Role;
import com.careflow.model.UserFactory;
import java.time.LocalTime;

public final class SampleData {
    private SampleData() { }

    public static HospitalData create() {
        HospitalData d = new HospitalData();

        String[] names = {"Cardiology", "Pediatrics", "Dermatology", "Neurology", "Orthopedics", "General Medicine", "Dentistry"};
        for (int i = 0; i < names.length; i++) d.getDepartments().add(new Department(String.format("DEP-%02d", i + 1), names[i]));

        d.getUsers().add(UserFactory.createUser(Role.ADMIN, "U-001", "Admin User", "admin", "admin123"));
        d.getUsers().add(UserFactory.createUser(Role.RECEPTIONIST, "U-002", "Mariam Reception", "reception", "reception123"));
        d.getUsers().add(UserFactory.createUser(Role.PHARMACIST, "U-003", "Omar Pharmacist", "pharmacist", "pharma123"));
        d.getUsers().add(UserFactory.createUser(Role.ACCOUNTANT, "U-004", "Salma Accountant", "accountant", "account123"));
        d.getUsers().add(doctor("D-001", "Dr. Ahmed", "dr.ahmed", d.getDepartments().get(0), "Cardiologist", 500));
        d.getUsers().add(doctor("D-002", "Dr. Sara", "dr.sara", d.getDepartments().get(1), "Pediatrician", 350));

        d.getMedicines().add(new Medicine("M-001", "Paracetamol 500mg", 8, 120, 30));
        d.getMedicines().add(new Medicine("M-002", "Amoxicillin 250mg", 24, 50, 25));
        d.getMedicines().add(new Medicine("M-003", "Ibuprofen 400mg", 12, 18, 20));
        d.getMedicines().add(new Medicine("M-004", "Omeprazole 20mg", 18, 40, 15));
        return d;
    }

    private static Doctor doctor(String id, String name, String username, Department dep, String specialty, double fee) {
        Doctor doc = (Doctor) UserFactory.createUser(Role.DOCTOR, id, name, username, "doctor123");
        doc.setDepartment(dep);
        doc.setSpecialty(specialty);
        doc.setFee(fee);
        doc.setStartTime(LocalTime.of(9, 0));
        doc.setEndTime(LocalTime.of(17, 0));
        doc.setSlotMinutes(30);
        return doc;
    }
}
