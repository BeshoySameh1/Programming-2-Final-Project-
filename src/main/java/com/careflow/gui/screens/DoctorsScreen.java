package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.dialogs.DepartmentDialog;
import com.careflow.gui.dialogs.DoctorDialog;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JPanel;

/** Admin screen: doctors (add, edit, deactivate) and departments. */
public class DoctorsScreen extends Screen {

    private final StyledTable doctors = new StyledTable(
            new String[] {"ID", "Name", "Department", "Specialty", "Working Hours", "Slot", "Fee (EGP)", "Status"},
            "No doctors yet. Add a department first, then add doctors.");
    private final StyledTable departments = new StyledTable(
            new String[] {"Department", "Description", "Doctors"},
            "No departments yet");

    public DoctorsScreen() {
        super("Doctors & Departments", "Administration");

        // doctors card
        AppButton addDoctor = new AppButton("+ Add Doctor", Theme.BLUE);
        AppButton edit = new AppButton("Edit", Theme.BLUE, false);
        AppButton deactivate = new AppButton("Deactivate", Theme.RED, false);
        addDoctor.addActionListener(e -> {
            if (new DoctorDialog(this).showDialog()) {
                Messages.success(this, "Doctor added.");
            }
        });
        edit.addActionListener(e -> {
            if (doctors.getSelectedRow() < 0) {
                Messages.selectRowFirst(this);
            }
        });
        deactivate.addActionListener(e -> {
            if (doctors.getSelectedRow() < 0) {
                Messages.selectRowFirst(this);
            } else {
                Messages.confirm(this, "Deactivate this doctor? Future appointments must be moved.");
            }
        });
        Card doctorsCard = new Card("Doctors", "Departments, specialties, working hours and fees",
                UI.row(10, edit, deactivate, addDoctor));
        doctors.setStatusColumn("Status");
        doctorsCard.body().add(doctors.inScroll(), BorderLayout.CENTER);

        // departments card
        AppButton addDepartment = new AppButton("+ Add Department", Theme.TEAL);
        addDepartment.addActionListener(e -> {
            if (new DepartmentDialog(this).showDialog()) {
                Messages.success(this, "Department added.");
            }
        });
        Card departmentsCard = new Card("Departments", null, addDepartment);
        departmentsCard.setPreferredSize(new Dimension(100, 230));
        departmentsCard.body().add(departments.inScroll(), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(doctorsCard, BorderLayout.CENTER);
        content.add(departmentsCard, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }
}
