package com.careflow.gui.screens;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.Card;
import com.careflow.gui.components.Messages;
import com.careflow.gui.components.RoundedPanel;
import com.careflow.gui.components.StyledTable;
import com.careflow.gui.components.UI;
import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Doctor workspace: patient summary, vitals, diagnosis, notes, prescription and Complete Visit. */
public class ConsultationScreen extends Screen {

    // patient header
    private final JLabel patientName = UI.label("No patient selected", Theme.CARD_TITLE, Theme.TITLE);
    private final JLabel patientInfo = UI.label("Call the next patient from the queue to start a consultation",
            Theme.SMALL, Theme.MUTED);

    // vitals tab
    private final JTextField bloodPressure = UI.field("e.g. 120/80");
    private final JTextField heartRate = UI.field("bpm");
    private final JTextField temperature = UI.field("°C");
    private final JTextField oxygen = UI.field("%");
    private final JTextField symptoms = UI.field("Describe the symptoms...");

    // diagnosis + notes tabs
    private final JTextField diagnosis = UI.field("Enter diagnosis or search condition...");
    private final JComboBox<String> testType = UI.combo(new String[] {"Blood test", "X-Ray", "ECG", "MRI", "Urine test"});
    private final JTextArea notes = UI.area(8);

    // prescription tab
    private final JComboBox<String> medicine = UI.combo(new String[] {});   // filled from the pharmacy later
    private final JTextField dosage = UI.field("e.g. 500 mg");
    private final JTextField frequency = UI.field("e.g. 3 times a day");
    private final JTextField days = UI.field("Days");
    private final JTextField quantity = UI.field("Qty");
    private final JTextField instructions = UI.field("e.g. after meals");
    private final StyledTable items = new StyledTable(
            new String[] {"Medicine", "Dosage", "Frequency", "Days", "Qty", "Instructions"},
            "No medicines added to this prescription");

    private final CardLayout tabs = new CardLayout();
    private final JPanel tabPanel = new JPanel(tabs);

    public ConsultationScreen() {
        super("Consultation", "Doctor workspace");

        // ---- patient header card ----
        AppButton complete = new AppButton("Complete Visit", Theme.GREEN);
        complete.addActionListener(e -> completeVisit());
        Card header = new Card();
        header.add(UI.vertical(patientName, UI.gap(4), patientInfo), BorderLayout.WEST);
        header.add(UI.rightRow(0, complete), BorderLayout.EAST);

        // ---- patient summary (left) ----
        Card summary = new Card("Patient Summary", null, null);
        summary.setPreferredSize(new Dimension(290, 400));
        summary.body().add(UI.vertical(
                UI.label("Allergies", Theme.SMALL_BOLD, Theme.RED),
                UI.gap(6),
                UI.label("—", Theme.NORMAL, Theme.TEXT),
                UI.gap(20),
                UI.label("Previous Visits", Theme.SMALL_BOLD, Theme.BLUE),
                UI.gap(6),
                UI.label("No previous visits", Theme.NORMAL, Theme.MUTED),
                UI.gap(20),
                UI.label("Previous Prescriptions", Theme.SMALL_BOLD, Theme.BLUE),
                UI.gap(6),
                UI.label("No previous prescriptions", Theme.NORMAL, Theme.MUTED)), BorderLayout.NORTH);

        // ---- tabs (right) ----
        tabPanel.setOpaque(false);
        tabPanel.add(vitalsTab(), "Vitals");
        tabPanel.add(diagnosisTab(), "Diagnosis");
        tabPanel.add(notesTab(), "Notes");
        tabPanel.add(prescriptionTab(), "Prescription");

        JPanel tabButtons = UI.toggleGroup(new String[] {"Vitals", "Diagnosis", "Notes", "Prescription"},
                "Vitals", Theme.BLUE, e -> tabs.show(tabPanel, e.getActionCommand()));

        Card work = new Card();
        work.add(tabButtons, BorderLayout.NORTH);
        work.body().add(tabPanel, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(18, 0));
        center.setOpaque(false);
        center.add(summary, BorderLayout.WEST);
        center.add(work, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel vitalsTab() {
        JPanel tiles = new JPanel(new GridLayout(2, 2, 16, 16));
        tiles.setOpaque(false);
        tiles.add(vitalTile("Blood Pressure (mmHg)", bloodPressure));
        tiles.add(vitalTile("Heart Rate (bpm)", heartRate));
        tiles.add(vitalTile("Temperature (°C)", temperature));
        tiles.add(vitalTile("Oxygen (%)", oxygen));
        return UI.vertical(
                UI.label("Vital Signs", Theme.CARD_TITLE, Theme.TITLE), UI.gap(12),
                tiles, UI.gap(18),
                UI.formField("Symptoms", symptoms));
    }

    /** Light box with a small title and an input, like the mockup vital tiles. */
    private JPanel vitalTile(String title, JTextField input) {
        RoundedPanel tile = new RoundedPanel(new BorderLayout(0, 6), 12, Theme.FIELD, Theme.BORDER);
        tile.setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));
        tile.add(UI.label(title, Theme.SMALL, Theme.MUTED), BorderLayout.NORTH);
        input.setBackground(java.awt.Color.WHITE);
        tile.add(input, BorderLayout.CENTER);
        return tile;
    }

    private JPanel diagnosisTab() {
        AppButton request = new AppButton("Request Test", Theme.BLUE, false);
        request.addActionListener(e -> Messages.success(this,
                testType.getSelectedItem() + " requested. It will be added to the medical record."));
        testType.setPreferredSize(new Dimension(180, 38));
        return UI.vertical(
                UI.formField("Diagnosis", diagnosis), UI.gap(18),
                UI.label("Medical Tests", Theme.SMALL_BOLD, Theme.TEXT), UI.gap(6),
                UI.row(10, testType, request));
    }

    private JPanel notesTab() {
        return UI.vertical(UI.formField("Clinical Notes", UI.areaScroll(notes)));
    }

    private JPanel prescriptionTab() {
        AppButton addItem = new AppButton("+ Add Medicine", Theme.BLUE);
        addItem.addActionListener(e -> addPrescriptionItem());

        JPanel form = UI.formGrid(3,
                UI.formField("Medicine *", medicine),
                UI.formField("Dosage *", dosage),
                UI.formField("Frequency *", frequency),
                UI.formField("Duration (days) *", days),
                UI.formField("Quantity *", quantity),
                UI.formField("Instructions", instructions));

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.add(UI.vertical(form, UI.gap(10), UI.rightRow(0, addItem)), BorderLayout.NORTH);
        p.add(items.inScroll(), BorderLayout.CENTER);
        return p;
    }

    /** Checks the prescription fields before adding a line. */
    private void addPrescriptionItem() {
        if (medicine.getSelectedItem() == null) {
            Messages.error(this, "No medicines in the pharmacy yet.");
        } else if (dosage.getText().trim().isEmpty() || frequency.getText().trim().isEmpty()) {
            Messages.error(this, "Dosage and frequency are required.");
        } else if (!days.getText().trim().matches("[1-9]\\d*") || !quantity.getText().trim().matches("[1-9]\\d*")) {
            Messages.error(this, "Days and quantity must be whole numbers bigger than 0.");
        } else {
            items.model().addRow(new Object[] {medicine.getSelectedItem(), dosage.getText(),
                    frequency.getText(), days.getText(), quantity.getText(), instructions.getText()});
        }
    }

    private void completeVisit() {
        if (patientName.getText().equals("No patient selected")) {
            Messages.info(this, "There is no patient in consultation now.");
        } else if (diagnosis.getText().trim().isEmpty()) {
            Messages.error(this, "Please write the diagnosis before completing the visit.");
        } else if (Messages.confirm(this, "Complete this visit? It cannot be edited after.")) {
            Messages.success(this, "Visit completed and saved to the medical record.");
        }
    }
}
