package com.careflow.gui.dialogs;

import com.careflow.gui.components.UI;
import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Add a new medicine or add stock to an existing one. */
public class StockDialog extends FormDialog {

    public static final String[] CATEGORIES = {"Antibiotic", "Painkiller", "Cardiac", "Allergy",
                                               "Vitamin", "Diabetes", "Other"};

    private final JTextField medicine = UI.field("e.g. Amoxicillin 500mg");
    private final JComboBox<String> category = UI.combo(CATEGORIES);
    private final JTextField quantity = UI.field("Units to add");
    private final JTextField reorderLevel = UI.field("Warn when stock is below");
    private final JTextField unitPrice = UI.field("EGP");

    public StockDialog(Component parent) {
        super(parent, "Add Stock", "If the medicine already exists, the quantity is added to its stock.");
        setForm(UI.formGrid(2,
                UI.formField("Medicine name *", medicine),
                UI.formField("Category", category),
                UI.formField("Quantity *", quantity),
                UI.formField("Reorder level *", reorderLevel),
                UI.formField("Unit price *", unitPrice)));
    }

    @Override
    protected String validateForm() {
        if (isEmpty(medicine) || isEmpty(quantity) || isEmpty(reorderLevel) || isEmpty(unitPrice)) {
            return "Please fill all fields marked with *";
        }
        if (!isWholeNumber(quantity) || Integer.parseInt(quantity.getText().trim()) == 0) {
            return "Quantity must be a whole number bigger than 0.";
        }
        if (!isWholeNumber(reorderLevel)) {
            return "Reorder level must be a whole number.";
        }
        if (!isPositiveNumber(unitPrice)) {
            return "Unit price must be a number bigger than 0.";
        }
        return null;
    }

    @Override
    protected void save() {
        // TODO: call HospitalFacade.addStock(...) when the logic part is connected
    }
}
