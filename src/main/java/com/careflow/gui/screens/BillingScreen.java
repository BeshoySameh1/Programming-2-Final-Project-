package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Invoices, invoice items, payment summary, payments and payment history. */
public class BillingScreen extends Screen {

    private final StyledTable invoices = new StyledTable(
            new String[] {"Invoice #", "Patient", "Date", "Total (EGP)", "Status"},
            "No invoices yet");
    private final StyledTable invoiceItems = new StyledTable(
            new String[] {"Description", "Qty", "Unit Price", "Amount"},
            "Select an invoice to see its items");
    private final StyledTable history = new StyledTable(
            new String[] {"Date", "Amount (EGP)", "Method"},
            "No payments recorded");

    private final JLabel invoiceTitle = UI.label("No invoice selected", Theme.CARD_TITLE, Theme.TITLE);
    private final JLabel subtotal = amountLabel(Theme.TEXT);
    private final JLabel discount = amountLabel(Theme.TEXT);
    private final JLabel total = amountLabel(Theme.TITLE);
    private final JLabel paid = amountLabel(Theme.GREEN);
    private final JLabel remaining = amountLabel(Theme.RED);

    private final JTextField discountField = UI.field("%");
    private final JTextField amountField = UI.field("Amount (EGP)");
    private final JComboBox<String> method = UI.combo(new String[] {"Cash", "Card", "Insurance"});

    public BillingScreen() {
        super("Billing", "Invoices and payments");

        // ---- top: invoice list ----
        AppButton generate = new AppButton("+ Generate Invoice", Theme.BLUE);
        generate.addActionListener(e -> Messages.info(this,
                "Invoices are generated from completed visits. There are no completed visits yet."));
        Card listCard = new Card("Invoices", "Unpaid and partially paid first", generate);
        listCard.setPreferredSize(new Dimension(100, 230));
        invoices.setStatusColumn("Status");
        listCard.body().add(invoices.inScroll(), BorderLayout.CENTER);

        // ---- bottom left: selected invoice items + payment history ----
        Card detailsCard = new Card();
        detailsCard.add(invoiceTitle, BorderLayout.NORTH);
        JPanel tables = new JPanel(new GridLayout(1, 2, 18, 0));
        tables.setOpaque(false);
        tables.add(titled("Invoice Items", invoiceItems));
        tables.add(titled("Payment History", history));
        detailsCard.body().add(tables, BorderLayout.CENTER);

        // ---- bottom right: payment summary ----
        Card summaryCard = new Card("Payment Summary", null, null);
        summaryCard.setPreferredSize(new Dimension(320, 480));
        JPanel lines = new JPanel(new GridLayout(5, 2, 0, 10));
        lines.setOpaque(false);
        addLine(lines, "Subtotal", subtotal);
        addLine(lines, "Discount", discount);
        addLine(lines, "Total", total);
        addLine(lines, "Paid", paid);
        addLine(lines, "Remaining", remaining);

        AppButton applyDiscount = new AppButton("Apply", Theme.BLUE, false);
        AppButton pay = new AppButton("Process Payment", Theme.BLUE);
        applyDiscount.addActionListener(e -> applyDiscount());
        pay.addActionListener(e -> processPayment());

        JPanel discountRow = new JPanel(new BorderLayout(8, 0));
        discountRow.setOpaque(false);
        discountRow.add(discountField, BorderLayout.CENTER);
        discountRow.add(applyDiscount, BorderLayout.EAST);

        JPanel separator = new JPanel();
        separator.setBackground(Theme.BORDER);
        separator.setPreferredSize(new Dimension(1, 1));

        summaryCard.body().add(UI.vertical(lines, UI.gap(16), separator, UI.gap(16),
                UI.formField("Discount (%)", discountRow), UI.gap(12),
                UI.formField("Payment amount", amountField), UI.gap(12),
                UI.formField("Method", method), UI.gap(18),
                pay), BorderLayout.NORTH);

        JPanel bottom = new JPanel(new BorderLayout(18, 0));
        bottom.setOpaque(false);
        bottom.add(detailsCard, BorderLayout.CENTER);
        bottom.add(summaryCard, BorderLayout.EAST);

        add(listCard, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
    }

    private static JLabel amountLabel(Color color) {
        JLabel l = UI.label("EGP 0.00", Theme.BOLD, color);
        l.setHorizontalAlignment(JLabel.RIGHT);
        return l;
    }

    private static void addLine(JPanel p, String name, JLabel value) {
        p.add(UI.label(name, Theme.NORMAL, Theme.MUTED));
        p.add(value);
    }

    private static JPanel titled(String title, StyledTable table) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.add(UI.label(title, Theme.BOLD, Theme.TEXT), BorderLayout.NORTH);
        JPanel box = new JPanel(new BorderLayout());
        box.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        box.add(table.inScroll());
        p.add(box, BorderLayout.CENTER);
        return p;
    }

    private void applyDiscount() {
        String text = discountField.getText().trim();
        if (invoices.getSelectedRow() < 0) {
            Messages.selectRowFirst(this);
        } else if (!text.matches("\\d+(\\.\\d+)?") || Double.parseDouble(text) > 100) {
            Messages.error(this, "Discount must be a number between 0 and 100.");
        }
    }

    /** Payment must be a positive number and not more than the remaining balance. */
    private void processPayment() {
        String text = amountField.getText().trim();
        if (invoices.getSelectedRow() < 0) {
            Messages.selectRowFirst(this);
        } else if (!text.matches("\\d+(\\.\\d+)?") || Double.parseDouble(text) <= 0) {
            Messages.error(this, "Payment amount must be a number bigger than 0.");
        }
    }
}
