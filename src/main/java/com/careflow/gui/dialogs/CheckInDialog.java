package com.careflow.gui.dialogs;

import com.careflow.gui.components.UI;
import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Receptionist checks a patient in: the patient gets a token and enters the queue. */
public class CheckInDialog extends FormDialog {

    private final JTextField appointmentId = UI.field("e.g. A-2001");
    private final JComboBox<String> priority = UI.combo(new String[] {"Normal", "Urgent", "Emergency"});

    public CheckInDialog(Component parent) {
        super(parent, "Check In Patient", "Urgent and emergency cases are served first when the priority rule is on.");
        setForm(UI.formGrid(1,
                UI.formField("Appointment ID *", appointmentId),
                UI.formField("Priority", priority)));
    }

    @Override
    protected String validateForm() {
        if (isEmpty(appointmentId)) {
            return "Appointment ID is required.";
        }
        return null;
    }

    @Override
    protected void save() {
        // TODO: call HospitalFacade.checkIn(...) when the logic part is connected
    }
}
