package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.StatCard;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.dialogs.FormDialog;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Reports between two dates: revenue, unpaid balances, consultations, cancellations. */
public class ReportsScreen extends Screen {

    private final JTextField from = UI.field("dd/mm/yyyy");
    private final JTextField to = UI.field("dd/mm/yyyy");
    private final JComboBox<String> type = UI.combo(new String[] {
        "Revenue", "Unpaid Balances", "Appointments", "Doctor Activity", "Medicine Stock"});
    private final StyledTable table = new StyledTable(
            new String[] {"Date", "Description", "Count", "Amount (EGP)"},
            "Choose a date range and click Generate");

    public ReportsScreen() {
        super("Reports", "Billing and hospital reports");

        // default range: this month
        LocalDate today = LocalDate.now();
        from.setText(today.withDayOfMonth(1).format(FormDialog.DATE_FORMAT));
        to.setText(today.format(FormDialog.DATE_FORMAT));

        from.setPreferredSize(new Dimension(130, 38));
        to.setPreferredSize(new Dimension(130, 38));
        type.setPreferredSize(new Dimension(170, 38));
        AppButton generate = new AppButton("Generate", Theme.BLUE);
        generate.addActionListener(e -> generate());

        JPanel filters = UI.row(10,
                UI.label("From", Theme.SMALL_BOLD, Theme.TEXT), from,
                UI.label("To", Theme.SMALL_BOLD, Theme.TEXT), to,
                UI.label("Report", Theme.SMALL_BOLD, Theme.TEXT), type, generate);

        JPanel cards = new JPanel(new GridLayout(1, 4, 18, 0));
        cards.setOpaque(false);
        cards.add(new StatCard("Total Revenue", "EGP 0", "in the selected range", Theme.GREEN, false));
        cards.add(new StatCard("Unpaid Balances", "EGP 0", "0 invoices", Theme.RED, false));
        cards.add(new StatCard("Consultations", "0", "completed", Theme.BLUE, false));
        cards.add(new StatCard("Cancellations", "0", "and no-shows", Theme.ORANGE, false));

        Card tableCard = new Card("Report Details", null, null);
        tableCard.body().add(table.inScroll(), BorderLayout.CENTER);

        add(UI.vertical(filters, UI.gap(18), cards), BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void generate() {
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(from.getText().trim(), FormDialog.DATE_FORMAT);
            end = LocalDate.parse(to.getText().trim(), FormDialog.DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            Messages.error(this, "Dates must be written as dd/mm/yyyy.");
            return;
        }
        if (end.isBefore(start)) {
            Messages.error(this, "The \"To\" date must be after the \"From\" date.");
            return;
        }
        Messages.info(this, "No data found between these dates.");
    }
}
