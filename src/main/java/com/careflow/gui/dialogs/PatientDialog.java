package com.careflow.gui.dialogs;

import com.careflow.gui.components.UI;
import java.awt.Component;
import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Register a new patient (or edit one). */
public class PatientDialog extends FormDialog {

    private final JTextField name = UI.field("e.g. Mona Hassan");
    private final JTextField phone = UI.field("e.g. 01012345678");
    private final JTextField birthDate = UI.field("dd/mm/yyyy");
    private final JComboBox<String> gender = UI.combo(new String[] {"Female", "Male"});
    private final JTextField address = UI.field("Street, city");
    private final JTextField emergencyName = UI.field("Contact name");
    private final JTextField emergencyPhone = UI.field("Contact phone");

    public PatientDialog(Component parent) {
        super(parent, "Register Patient", "A unique patient ID is created automatically.");
        setForm(UI.formGrid(2,
                UI.formField("Full name *", name),
                UI.formField("Phone *", phone),
                UI.formField("Date of birth *", birthDate),
                UI.formField("Gender", gender),
                UI.formField("Address *", address),
                UI.formField("Emergency contact name *", emergencyName),
                UI.formField("Emergency contact phone *", emergencyPhone)));
    }

    @Override
    protected String validateForm() {
        if (isEmpty(name) || isEmpty(phone) || isEmpty(birthDate) || isEmpty(address)
                || isEmpty(emergencyName) || isEmpty(emergencyPhone)) {
            return "Please fill all fields marked with *";
        }
        if (!name.getText().trim().matches("[a-zA-Z .'-]+")) {
            return "Name can contain letters only.";
        }
        if (!phone.getText().trim().matches("01\\d{9}")) {
            return "Phone must be 11 digits and start with 01.";
        }
        if (!emergencyPhone.getText().trim().matches("01\\d{9}")) {
            return "Emergency phone must be 11 digits and start with 01.";
        }
        LocalDate dob = readDate(birthDate);
        if (dob == null || dob.isAfter(LocalDate.now()) || dob.isBefore(LocalDate.now().minusYears(130))) {
            return "Date of birth must be a real past date (dd/mm/yyyy).";
        }
        return null;
    }

    @Override
    protected void save() {
        // TODO: call HospitalFacade.registerPatient(...) when the logic part is connected
    }
}
