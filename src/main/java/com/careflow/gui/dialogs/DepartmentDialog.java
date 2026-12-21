package com.careflow.gui.dialogs;

import com.careflow.gui.components.UI;
import java.awt.Component;
import javax.swing.JTextField;

/** Add a new department (Cardiology, Pediatrics ...). */
public class DepartmentDialog extends FormDialog {

    private final JTextField name = UI.field("e.g. Cardiology");
    private final JTextField description = UI.field("Short description");

    public DepartmentDialog(Component parent) {
        super(parent, "Add Department", "New departments can be added at any time.");
        setForm(UI.formGrid(1,
                UI.formField("Department name *", name),
                UI.formField("Description", description)));
    }

    @Override
    protected String validateForm() {
        if (isEmpty(name)) {
            return "Department name is required.";
        }
        if (!name.getText().trim().matches("[a-zA-Z ]+")) {
            return "Department name can contain letters only.";
        }
        return null;
    }

    @Override
    protected void save() {
        // TODO: call HospitalFacade.addDepartment(...) when the logic part is connected
    }
}
