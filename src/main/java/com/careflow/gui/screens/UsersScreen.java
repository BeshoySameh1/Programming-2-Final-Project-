package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.dialogs.UserDialog;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JComboBox;

/** Admin screen: system users and system settings (queue rule). */
public class UsersScreen extends Screen {

    private final StyledTable users = new StyledTable(
            new String[] {"Username", "Full Name", "Role", "Status"},
            "No users yet");
    private final JComboBox<String> queueRule = UI.combo(new String[] {
        "First come, first served", "Priority cases first"});

    public UsersScreen() {
        super("Users & Settings", "Administration");

        AppButton add = new AppButton("+ Add User", Theme.BLUE);
        AppButton deactivate = new AppButton("Deactivate", Theme.RED, false);
        add.addActionListener(e -> {
            if (new UserDialog(this).showDialog()) {
                Messages.success(this, "User created.");
            }
        });
        deactivate.addActionListener(e -> {
            if (users.getSelectedRow() < 0) {
                Messages.selectRowFirst(this);
            } else {
                Messages.confirm(this, "Deactivate this user? They will not be able to log in.");
            }
        });
        Card usersCard = new Card("System Users", "Each user has one role", UI.row(10, deactivate, add));
        users.setStatusColumn("Status");
        usersCard.body().add(users.inScroll(), BorderLayout.CENTER);

        AppButton save = new AppButton("Save Settings", Theme.TEAL);
        save.addActionListener(e -> Messages.success(this, "Queue rule set to: " + queueRule.getSelectedItem()));
        queueRule.setPreferredSize(new Dimension(240, 38));
        Card settings = new Card("Queue Settings", "How the next patient is chosen when the doctor clicks Call Next", null);
        settings.body().add(UI.row(10, UI.label("Queue rule", Theme.SMALL_BOLD, Theme.TEXT), queueRule, save),
                BorderLayout.CENTER);

        add(usersCard, BorderLayout.CENTER);
        add(settings, BorderLayout.SOUTH);
    }
}
