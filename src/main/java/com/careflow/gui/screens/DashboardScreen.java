package com.careflow.gui.screens;

import com.careflow.gui.components.BarChart;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.StatCard;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JPanel;

/** Overview screen: number cards, weekly chart, recent activity and today's schedule. */
public class DashboardScreen extends Screen {

    private final StatCard patientsToday = new StatCard("Patients Today", "0", "No visits yet today", Theme.BLUE, true);
    private final StatCard appointments = new StatCard("Appointments", "0", "0 awaiting check-in", Theme.TEAL, true);
    private final StatCard waiting = new StatCard("Waiting Queue", "0", "Average wait 0 min", Theme.ORANGE, true);
    private final StatCard revenue = new StatCard("Revenue Today", "EGP 0", "No payments yet", Theme.PURPLE, true);

    private final StatCard registered = new StatCard("Registered Patients", "0", null, Theme.BLUE, false);
    private final StatCard completed = new StatCard("Completed Consultations", "0", null, Theme.GREEN, false);
    private final StatCard cancelled = new StatCard("Cancellations", "0", null, Theme.RED, false);
    private final StatCard lowStock = new StatCard("Low-Stock Medicines", "0", null, Theme.ORANGE, false);

    private final BarChart chart = new BarChart();
    private final StyledTable schedule = new StyledTable(
            new String[] {"Time", "Doctor", "Patient", "Department", "Status"},
            "No appointments scheduled for today");

    public DashboardScreen() {
        super("Dashboard", "Hospital operations • Today");

        // first row: the 4 main cards like the mockup
        JPanel mainCards = new JPanel(new GridLayout(1, 4, 18, 0));
        mainCards.setOpaque(false);
        mainCards.add(patientsToday);
        mainCards.add(appointments);
        mainCards.add(waiting);
        mainCards.add(revenue);

        // second row: the other numbers the project asks for
        JPanel moreCards = new JPanel(new GridLayout(1, 4, 18, 0));
        moreCards.setOpaque(false);
        moreCards.add(registered);
        moreCards.add(completed);
        moreCards.add(cancelled);
        moreCards.add(lowStock);

        // middle row: chart + recent activity
        Card chartCard = new Card("Appointments Overview", "Weekly visits and completed consultations", null);
        chartCard.body().add(chart, BorderLayout.CENTER);

        Card activityCard = new Card("Recent Activity", null, null);
        activityCard.setPreferredSize(new Dimension(340, 300));
        activityCard.body().add(UI.emptyText("No activity yet"), BorderLayout.CENTER);

        JPanel middle = new JPanel(new BorderLayout(18, 0));
        middle.setOpaque(false);
        middle.add(chartCard, BorderLayout.CENTER);
        middle.add(activityCard, BorderLayout.EAST);

        // bottom: today's schedule table
        Card scheduleCard = new Card("Today's Schedule", null, null);
        schedule.setStatusColumn("Status");
        scheduleCard.body().add(schedule.inScroll(), BorderLayout.CENTER);
        scheduleCard.setPreferredSize(new Dimension(100, 240));

        JPanel content = UI.vertical(mainCards, UI.gap(18), moreCards, UI.gap(18), middle, UI.gap(18), scheduleCard);
        add(content, BorderLayout.CENTER);
    }
}
