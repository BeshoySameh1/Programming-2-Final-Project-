package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.StatCard;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.dialogs.CheckInDialog;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JPanel;

/** Live patient queue: check in, call next patient, mark no response. */
public class QueueScreen extends Screen {

    private final StatCard waiting = new StatCard("Waiting", "0", "patients", Theme.ORANGE, false);
    private final StatCard called = new StatCard("Called", "0", "patients", Theme.BLUE, false);
    private final StatCard inConsultation = new StatCard("In Consultation", "0", "patients", Theme.GREEN, false);
    private final StatCard avgWait = new StatCard("Avg. Wait", "0 min", "today", Theme.PURPLE, false);

    private final StyledTable table = new StyledTable(
            new String[] {"Token", "Patient", "Doctor", "Priority", "Wait Time", "Status"},
            "The queue is empty. Check a patient in to add them.");

    public QueueScreen() {
        super("Patient Queue", "Live queue • updates automatically");

        JPanel cards = new JPanel(new GridLayout(1, 4, 18, 0));
        cards.setOpaque(false);
        cards.add(waiting);
        cards.add(called);
        cards.add(inConsultation);
        cards.add(avgWait);

        AppButton checkIn = new AppButton("+ Check In", Theme.BLUE, false);
        AppButton noResponse = new AppButton("No Response", Theme.RED, false);
        AppButton callNext = new AppButton("Call Next Patient", Theme.TEAL);

        checkIn.addActionListener(e -> {
            if (new CheckInDialog(this).showDialog()) {
                Messages.success(this, "Patient checked in and added to the queue.");
            }
        });
        callNext.addActionListener(e -> {
            if (table.getRowCount() == 0) {
                Messages.info(this, "There are no waiting patients.");
            }
        });
        noResponse.addActionListener(e -> {
            if (table.getSelectedRow() < 0) {
                Messages.selectRowFirst(this);
            } else if (Messages.confirm(this, "Mark this patient as not responding?")) {
                refresh();
            }
        });

        Card queueCard = new Card("Live Patient Queue", "Tokens are served by the active queue rule",
                UI.row(10, checkIn, noResponse, callNext));
        table.setStatusColumn("Status");
        queueCard.body().add(table.inScroll(), BorderLayout.CENTER);

        add(cards, BorderLayout.NORTH);
        add(queueCard, BorderLayout.CENTER);
    }
}
