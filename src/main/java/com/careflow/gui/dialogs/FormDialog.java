package com.careflow.gui.dialogs;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.UI;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Base class of all the "Add / Book / Edit" dialogs.
 * A child class adds its fields with setForm(...) and writes validate() and save().
 */
public abstract class FormDialog extends JDialog {

    private final JLabel errorLabel = UI.label(" ", Theme.SMALL_BOLD, Theme.RED);
    private boolean saved = false;

    protected FormDialog(Component parent, String title, String subtitle) {
        super(SwingUtilities.getWindowAncestor(parent), title, Dialog.ModalityType.APPLICATION_MODAL);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        root.add(UI.vertical(
                UI.label(title, Theme.font(java.awt.Font.BOLD, 18), Theme.TITLE),
                UI.gap(4),
                UI.label(subtitle, Theme.SMALL, Theme.MUTED)), BorderLayout.NORTH);

        AppButton cancel = new AppButton("Cancel", Theme.BLUE, false);
        AppButton save = new AppButton("Save", Theme.BLUE);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> onSave());
        getRootPane().setDefaultButton(save);   // Enter = Save

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(errorLabel, BorderLayout.WEST);
        bottom.add(UI.rightRow(10, cancel, save), BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
    }

    /** Child classes call this once with their form fields. */
    protected void setForm(JComponent form) {
        getContentPane().add(form, BorderLayout.CENTER);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(getOwner());
    }

    /** Returns null when the form is correct, otherwise the error message to show. */
    protected abstract String validateForm();

    /** Called only when validateForm() returned null. */
    protected abstract void save();

    private void onSave() {
        String error = validateForm();
        if (error != null) {
            errorLabel.setText(error);
            return;
        }
        save();
        saved = true;
        dispose();
    }

    /** Shows the dialog and returns true if the user pressed Save with a valid form. */
    public boolean showDialog() {
        setVisible(true);
        return saved;
    }

    // ---- small checks used by all dialogs ----

    protected static boolean isEmpty(JTextField f) {
        return f.getText().trim().isEmpty();
    }

    protected static boolean isPositiveNumber(JTextField f) {
        try {
            return Double.parseDouble(f.getText().trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    protected static boolean isWholeNumber(JTextField f) {
        return f.getText().trim().matches("\\d+");
    }

    /** Date must be written as dd/mm/yyyy and be a real date. Returns null if it is wrong. */
    protected static LocalDate readDate(JTextField f) {
        try {
            return LocalDate.parse(f.getText().trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
}
