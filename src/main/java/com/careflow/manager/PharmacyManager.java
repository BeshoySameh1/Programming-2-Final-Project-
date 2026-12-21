package com.careflow.manager;


import java.util.Collections;
import com.careflow.exception.OutOfStockException;
import com.careflow.exception.ValidationException;
import com.careflow.model.InvoiceItem;
import com.careflow.model.Medicine;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pattern tag: Observer (Behavioral) - Subject
 * Pattern tag: Facade (Structural) - Subsystem class
 */
public class PharmacyManager {
    private final List<Medicine> medicines;
    private final List<PharmacyLowStockObserver> lowStockObservers = new ArrayList<>();

    public PharmacyManager() { this(new ArrayList<>()); }
    public PharmacyManager(List<Medicine> medicines) {
        if (medicines == null) throw new ValidationException("Medicine list is required.");
        this.medicines = medicines;
    }

    public void addMedicine(Medicine m) {
        if (m == null) throw new ValidationException("Medicine cannot be null.");
        if (findById(m.getId()) != null) throw new ValidationException("Duplicate medicine id " + m.getId());
        medicines.add(m);
    }

    public Medicine findById(String id) {
        for (Medicine m : medicines) if (m.getId().equals(id)) return m;
        return null;
    }

    public List<Medicine> search(String text) {
        List<Medicine> out = new ArrayList<>();
        String t = text == null ? "" : text.trim().toLowerCase();
        for (Medicine m : medicines) if (m.getName().toLowerCase().contains(t)) out.add(m);
        return out;
    }

    public void addStock(String id, int quantity) {
        Medicine m = findById(id);
        if (m == null) throw new ValidationException("Unknown medicine: " + id);
        boolean wasLow = m.isLowStock();
        m.addStock(quantity);
        if (!wasLow && m.isLowStock()) notifyLowStock(m);
    }

    public List<Medicine> getLowStock() {
        List<Medicine> out = new ArrayList<>();
        for (Medicine m : medicines) if (m.isLowStock()) out.add(m);
        return out;
    }

    public List<Medicine> getAll() { return Collections.unmodifiableList(new ArrayList<>(medicines)); }

    public void addLowStockObserver(PharmacyLowStockObserver observer) {
        if (observer == null) throw new ValidationException("Pharmacy observer is required.");
        if (!lowStockObservers.contains(observer)) lowStockObservers.add(observer);
    }

    public void removeLowStockObserver(PharmacyLowStockObserver observer) {
        lowStockObservers.remove(observer);
    }

    /**
     * Dispenses quantities[i] of item i (full or partial).
     * All checks run BEFORE any stock changes, so a failure leaves stock and prescription untouched.
     * Returns one InvoiceItem per medicine actually dispensed.
     */
    public List<InvoiceItem> dispense(Prescription p, int[] quantities) {
        if (p == null) throw new ValidationException("Prescription not found.");
        if (!p.isOpen())
            throw new ValidationException("Prescription " + p.getId() + " is " + p.getStatus() + " and cannot be dispensed.");
        List<PrescriptionItem> items = p.getItems();
        if (quantities == null || quantities.length != items.size())
            throw new ValidationException("One quantity is required for each prescription item.");

        // 1) validate everything first
        Map<Medicine, Integer> needed = new HashMap<>();   // same medicine may appear on two lines
        int total = 0;
        for (int i = 0; i < items.size(); i++) {
            PrescriptionItem item = items.get(i);
            Medicine inInventory = findById(item.getMedicine().getId());
            if (inInventory == null || inInventory != item.getMedicine())
                throw new ValidationException(item.getMedicine().getName() + " is not the inventory medicine for this prescription.");
            int q = quantities[i];
            String name = item.getMedicine().getName();
            if (q < 0) throw new ValidationException(name + ": quantity cannot be negative.");
            if (q > item.getRemaining())
                throw new ValidationException(name + ": only " + item.getRemaining() + " left to dispense.");
            needed.merge(item.getMedicine(), q, Integer::sum);
            total += q;
        }
        if (total == 0) throw new ValidationException("Enter a quantity greater than zero for at least one item.");
        for (Map.Entry<Medicine, Integer> e : needed.entrySet())
            if (e.getValue() > e.getKey().getStock())
                throw new OutOfStockException(e.getKey().getName() + ": requested " + e.getValue()
                        + " but only " + e.getKey().getStock() + " in stock.");

        // 2) apply
        Map<Medicine, Boolean> wasLow = new HashMap<>();
        for (Medicine medicine : needed.keySet()) wasLow.put(medicine, medicine.isLowStock());
        List<InvoiceItem> invoiceItems = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            int q = quantities[i];
            if (q == 0) continue;
            PrescriptionItem item = items.get(i);
            item.getMedicine().removeStock(q);
            item.addDispensed(q);
            invoiceItems.add(new InvoiceItem(item.getMedicine().getName() + " x" + q,
                    q * item.getMedicine().getPrice()));
        }
        p.updateStatus();
        for (Medicine medicine : needed.keySet())
            if (!wasLow.get(medicine) && medicine.isLowStock()) notifyLowStock(medicine);
        return invoiceItems;
    }

    private void notifyLowStock(Medicine medicine) {
        for (PharmacyLowStockObserver observer : Collections.unmodifiableList(new ArrayList<>(lowStockObservers)))
            observer.lowStockReached(medicine);
    }
}
