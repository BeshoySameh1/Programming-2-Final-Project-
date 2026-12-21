package com.careflow.gui.dialogs;

import com.careflow.gui.components.UI;
import java.awt.Component;
import java.util.Arrays;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Admin creates a new system user and chooses the role. */
public class UserDialog extends FormDialog {

    public static final String[] ROLES = {"Administrator", "Receptionist", "Doctor", "Pharmacist", "Accountant"};

    private final JTextField name = UI.field("Full name");
    private final JTextField username = UI.field("e.g. mona.hassan");
    private final JPasswordField password = UI.passwordField();
    private final JPasswordField confirm = UI.passwordField();
    private final JComboBox<String> role = UI.combo(ROLES);

    public UserDialog(Component parent) {
        super(parent, "Add User", "The role decides which screens the user can open.");
        setForm(UI.formGrid(2,
                UI.formField("Full name *", name),
                UI.formField("Username *", username),
                UI.formField("Password *", password),
                UI.formField("Confirm password *", confirm),
                UI.formField("Role", role)));
    }

    @Override
    protected String validateForm() {
        if (isEmpty(name) || isEmpty(username) || password.getPassword().length == 0) {
            return "Please fill all fields marked with *";
        }
        if (!username.getText().trim().matches("[a-zA-Z0-9._]{3,20}")) {
            return "Username: 3-20 letters, digits, dot or underscore.";
        }
        if (password.getPassword().length < 6) {
            return "Password must be at least 6 characters.";
        }
        if (!Arrays.equals(password.getPassword(), confirm.getPassword())) {
            return "The two passwords are not the same.";
        }
        return null;
    }

    @Override
    protected void save() {
        // TODO: call HospitalFacade.createUser(...) when the logic part is connected
    }
}
