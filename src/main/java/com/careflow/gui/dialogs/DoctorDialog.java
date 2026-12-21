package com.careflow.gui.dialogs;

import com.careflow.gui.components.UI;
import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Add or edit a doctor: department, specialty, working hours, slot length and fee. */
public class DoctorDialog extends FormDialog {

    private static final String[] HOURS = {"08:00", "09:00", "10:00", "11:00", "12:00",
                                           "13:00", "14:00", "15:00", "16:00"};

    private final JTextField name = UI.field("e.g. Dr. Ahmed Ali");
    private final JTextField phone = UI.field("e.g. 01012345678");
    private final JComboBox<String> department = UI.combo(new String[] {});
    private final JTextField specialty = UI.field("e.g. Cardiologist");
    private final JComboBox<String> startTime = UI.combo(HOURS);
    private final JComboBox<String> endTime = UI.combo(HOURS);
    private final JComboBox<String> slotMinutes = UI.combo(new String[] {"15", "20", "30", "45", "60"});
    private final JTextField fee = UI.field("EGP");

    public DoctorDialog(Component parent) {
        super(parent, "Add Doctor", "The doctor works on the chosen hours every working day.");
        endTime.setSelectedItem("15:00");
        slotMinutes.setSelectedItem("30");
        setForm(UI.formGrid(2,
                UI.formField("Full name *", name),
                UI.formField("Phone *", phone),
                UI.formField("Department *", department),
                UI.formField("Specialty *", specialty),
                UI.formField("Starts at", startTime),
                UI.formField("Ends at", endTime),
                UI.formField("Appointment length (minutes)", slotMinutes),
                UI.formField("Consultation fee *", fee)));
    }

    @Override
    protected String validateForm() {
        if (isEmpty(name) || isEmpty(phone) || isEmpty(specialty) || isEmpty(fee)) {
            return "Please fill all fields marked with *";
        }
        if (department.getSelectedItem() == null) {
            return "There are no departments yet. Add a department first.";
        }
        if (!phone.getText().trim().matches("01\\d{9}")) {
            return "Phone must be 11 digits and start with 01.";
        }
        if (startTime.getSelectedIndex() >= endTime.getSelectedIndex()) {
            return "End time must be after start time.";
        }
        if (!isPositiveNumber(fee)) {
            return "Fee must be a number bigger than 0.";
        }
        return null;
    }

    @Override
    protected void save() {
        // TODO: call HospitalFacade.addDoctor(...) when the logic part is connected
    }
}
