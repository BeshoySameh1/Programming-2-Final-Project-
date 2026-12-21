package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.dialogs.StockDialog;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Medication inventory and pending prescriptions (dispense, partial, reject). */
public class PharmacyScreen extends Screen {

    private final JTextField search = UI.field("Search medication...");
    private final JComboBox<String> stockFilter = UI.combo(new String[] {"All", "In Stock", "Low Stock", "Out of Stock"});
    private final StyledTable inventory = new StyledTable(
            new String[] {"Medication", "Category", "Stock", "Reorder Level", "Unit Price", "Status"},
            "No medicines in the inventory. Click \"+ Add Stock\" to add one.");
    private final StyledTable prescriptions = new StyledTable(
            new String[] {"Rx ID", "Patient", "Doctor", "Items", "Date", "Status"},
            "No pending prescriptions");

    private final CardLayout pages = new CardLayout();
    private final JPanel pagePanel = new JPanel(pages);

    public PharmacyScreen() {
        super("Pharmacy", "Inventory and prescriptions");

        pagePanel.setOpaque(false);
        pagePanel.add(inventoryCard(), "Inventory");
        pagePanel.add(prescriptionsCard(), "Pending Prescriptions");

        JPanel toggle = UI.toggleGroup(new String[] {"Inventory", "Pending Prescriptions"}, "Inventory",
                Theme.BLUE, e -> pages.show(pagePanel, e.getActionCommand()));

        add(toggle, BorderLayout.NORTH);
        add(pagePanel, BorderLayout.CENTER);
    }

    private Card inventoryCard() {
        AppButton addStock = new AppButton("+ Add Stock", Theme.BLUE);
        addStock.addActionListener(e -> {
            if (new StockDialog(this).showDialog()) {
                Messages.success(this, "Stock updated.");
            }
        });
        search.setPreferredSize(new Dimension(240, 38));
        stockFilter.setPreferredSize(new Dimension(140, 38));

        Card card = new Card("Medication Inventory", "Stock levels, reorder thresholds and low-stock alerts",
                UI.row(10, search, stockFilter, addStock));
        inventory.setStatusColumn("Status");
        card.body().add(inventory.inScroll(), BorderLayout.CENTER);
        return card;
    }

    private Card prescriptionsCard() {
        AppButton dispense = new AppButton("Dispense", Theme.GREEN);
        AppButton partial = new AppButton("Partial Dispense", Theme.ORANGE, false);
        AppButton reject = new AppButton("Reject", Theme.RED, false);

        dispense.addActionListener(e -> needsSelection());
        partial.addActionListener(e -> needsSelection());
        reject.addActionListener(e -> {
            if (prescriptions.getSelectedRow() < 0) {
                Messages.selectRowFirst(this);
                return;
            }
            String reason = javax.swing.JOptionPane.showInputDialog(this, "Reason for rejecting:");
            if (reason != null && reason.trim().isEmpty()) {
                Messages.error(this, "A reason is required to reject a prescription.");
            }
        });

        Card card = new Card("Pending Prescriptions", "Check availability before dispensing",
                UI.row(10, reject, partial, dispense));
        prescriptions.setStatusColumn("Status");
        card.body().add(prescriptions.inScroll(), BorderLayout.CENTER);
        card.body().add(UI.label("Dispensing more than the available stock is not allowed.",
                Theme.SMALL, Theme.MUTED), BorderLayout.SOUTH);
        return card;
    }

    private void needsSelection() {
        if (prescriptions.getSelectedRow() < 0) {
            Messages.selectRowFirst(this);
        }
    }
}
