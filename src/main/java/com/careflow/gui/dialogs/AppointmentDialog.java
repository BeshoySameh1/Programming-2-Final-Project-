package com.careflow.gui.dialogs;

import com.careflow.gui.components.UI;
import java.awt.Component;
import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Book (or reschedule) an appointment: patient, department, doctor, date and a free slot. */
public class AppointmentDialog extends FormDialog {

    private final JTextField patientId = UI.field("e.g. P-1001");
    private final JComboBox<String> department = UI.combo(new String[] {});  // filled from the system later
    private final JComboBox<String> doctor = UI.combo(new String[] {});      // doctors of the chosen department
    private final JTextField date = UI.field("dd/mm/yyyy");
    private final JComboBox<String> slot = UI.combo(timeSlots());
    private final JTextField reason = UI.field("Reason for the visit");

    public AppointmentDialog(Component parent, String title) {
        super(parent, title, "Only free slots inside the doctor's working hours can be chosen.");
        setForm(UI.formGrid(2,
                UI.formField("Patient ID *", patientId),
                UI.formField("Department *", department),
                UI.formField("Doctor *", doctor),
                UI.formField("Date *", date),
                UI.formField("Time slot *", slot),
                UI.formField("Reason", reason)));
    }

    /** 08:00, 08:30 ... 14:30 */
    private static String[] timeSlots() {
        String[] slots = new String[14];
        for (int i = 0; i < slots.length; i++) {
            int hour = 8 + i / 2;
            String minute = (i % 2 == 0) ? "00" : "30";
            slots[i] = String.format("%02d:%s", hour, minute);
        }
        return slots;
    }

    @Override
    protected String validateForm() {
        if (isEmpty(patientId) || isEmpty(date)) {
            return "Please fill all fields marked with *";
        }
        if (department.getSelectedItem() == null) {
            return "There are no departments yet. The admin must add them first.";
        }
        if (doctor.getSelectedItem() == null) {
            return "Please choose a doctor.";
        }
        LocalDate d = readDate(date);
        if (d == null) {
            return "Date must be written as dd/mm/yyyy.";
        }
        if (d.isBefore(LocalDate.now())) {
            return "You cannot book an appointment in the past.";
        }
        return null;
    }

    @Override
    protected void save() {
        // TODO: call HospitalFacade.bookAppointment(...) when the logic part is connected
    }
}
