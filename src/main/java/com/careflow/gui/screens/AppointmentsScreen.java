package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.ScheduleGrid;
import com.careflow.gui.components.UI;
import com.careflow.gui.dialogs.AppointmentDialog;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Doctor schedule with day / week / month view, booking, rescheduling and cancelling. */
public class AppointmentsScreen extends Screen {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy");

    private LocalDate shownDate = LocalDate.now();
    private final JLabel dateLabel = UI.label("", Theme.SMALL, Theme.MUTED);
    private final JComboBox<String> doctorFilter = UI.combo(new String[] {"All doctors"});
    private final ScheduleGrid grid = new ScheduleGrid();

    public AppointmentsScreen() {
        super("Appointments", "Doctor schedules and bookings");

        AppButton previous = new AppButton("<", Theme.BLUE, false);
        AppButton next = new AppButton(">", Theme.BLUE, false);
        previous.addActionListener(e -> moveDays(-1));
        next.addActionListener(e -> moveDays(1));
        previous.getAccessibleContext().setAccessibleName("Previous day");
        next.getAccessibleContext().setAccessibleName("Next day");

        JPanel viewToggle = UI.toggleGroup(new String[] {"Day", "Week", "Month"}, "Week", Theme.BLUE, null);
        doctorFilter.setPreferredSize(new Dimension(150, 36));

        AppButton book = new AppButton("+ Book Appointment", Theme.BLUE);
        book.addActionListener(e -> {
            if (new AppointmentDialog(this, "Book Appointment").showDialog()) {
                Messages.success(this, "Appointment booked.");
            }
        });

        // top card: title + date + controls (like the mockup)
        Card header = new Card("Doctor Schedule", null, UI.row(8, previous, next, viewToggle, doctorFilter, book));
        header.body().add(dateLabel, BorderLayout.CENTER);
        updateDateLabel();

        // schedule grid card
        Card gridCard = new Card();
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new com.careflow.gui.components.ThinScrollBarUI());
        gridCard.body().add(scroll, BorderLayout.CENTER);

        AppButton reschedule = new AppButton("Reschedule", Theme.BLUE, false);
        AppButton cancel = new AppButton("Cancel Appointment", Theme.RED, false);
        reschedule.addActionListener(e -> Messages.info(this, "Select an appointment in the schedule first."));
        cancel.addActionListener(e -> Messages.info(this, "Select an appointment in the schedule first."));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(UI.label("Select a slot to view, reschedule, cancel, or book an appointment.",
                Theme.SMALL, Theme.MUTED), BorderLayout.WEST);
        bottom.add(UI.rightRow(10, reschedule, cancel), BorderLayout.EAST);
        gridCard.body().add(bottom, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(gridCard, BorderLayout.CENTER);
    }

    private void moveDays(int days) {
        shownDate = shownDate.plusDays(days);
        updateDateLabel();
        refresh();
    }

    private void updateDateLabel() {
        dateLabel.setText(shownDate.format(DAY_FORMAT));
    }
}
