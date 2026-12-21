package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.dialogs.PatientDialog;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Patient directory: search, register, edit and view history of patients. */
public class PatientsScreen extends Screen {

    private final JTextField search = UI.field("Search patients...");
    private final JComboBox<String> searchBy = UI.combo(new String[] {"Name", "Patient ID", "Phone"});
    private final JComboBox<String> statusFilter = UI.combo(new String[] {"All", "Active", "Inactive"});
    private final StyledTable table = new StyledTable(
            new String[] {"Patient ID", "Name", "Phone", "Age", "Last Visit", "Status"},
            "No patients registered yet. Click \"+ Add Patient\" to register the first one.");
    private final JLabel countLabel = UI.label("Showing 0 patients", Theme.SMALL, Theme.MUTED);

    public PatientsScreen() {
        super("Patients", "Patient directory");

        AppButton add = new AppButton("+ Add Patient", Theme.BLUE);
        add.addActionListener(e -> {
            if (new PatientDialog(this).showDialog()) {
                Messages.success(this, "Patient registered successfully.");
                refresh();
            }
        });

        search.setPreferredSize(new java.awt.Dimension(260, 38));
        searchBy.setPreferredSize(new java.awt.Dimension(130, 38));
        statusFilter.setPreferredSize(new java.awt.Dimension(110, 38));
        JPanel tools = UI.row(10, search, searchBy, statusFilter, add);

        Card card = new Card("Patient Directory", "Search, filter, and manage patient records", tools);
        table.setStatusColumn("Status");
        card.body().add(table.inScroll(), BorderLayout.CENTER);

        AppButton edit = new AppButton("Edit", Theme.BLUE, false);
        AppButton history = new AppButton("View History", Theme.BLUE, false);
        AppButton deactivate = new AppButton("Deactivate", Theme.RED, false);
        edit.addActionListener(e -> needsSelection());
        history.addActionListener(e -> needsSelection());
        deactivate.addActionListener(e -> {
            if (table.getSelectedRow() < 0) {
                Messages.selectRowFirst(this);
            } else if (Messages.confirm(this, "Deactivate this patient?")) {
                refresh();
            }
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(countLabel, BorderLayout.WEST);
        bottom.add(UI.rightRow(10, history, edit, deactivate), BorderLayout.EAST);
        card.body().add(bottom, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private void needsSelection() {
        if (table.getSelectedRow() < 0) {
            Messages.selectRowFirst(this);
        }
    }

    @Override
    public void refresh() {
        countLabel.setText("Showing " + table.getRowCount() + " patients");
    }
}
