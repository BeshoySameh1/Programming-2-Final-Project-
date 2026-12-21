package com.careflow;

import static org.junit.jupiter.api.Assertions.*;

import com.careflow.exception.*;
import com.careflow.manager.*;
import com.careflow.model.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Member3Test {
    Patient pt; Doctor doc; Appointment ap;
    PharmacyManager pharmacy; BillingManager billing; Medicine para; Prescription rx;

    @BeforeEach void setUp() {
        pt = new Patient("P1", "Mona"); doc = new Doctor("D1", "Dr Ahmed", 500); ap = new Appointment("A1", pt, doc);
        pharmacy = new PharmacyManager(); billing = new BillingManager();
        para = new Medicine("M1", "Paracetamol", 8, 10, 3); pharmacy.addMedicine(para);
        rx = new PrescriptionBuilder().setId("RX-1").setAppointment(ap)
                .addItem(new PrescriptionItem(para, "500mg", "3x daily", 5, 15)).build();
    }

    // ---- normal ----
    @Test void partialThenFullDispense() {
        List<InvoiceItem> items = pharmacy.dispense(rx, new int[]{10});
        assertEquals(PrescriptionStatus.PARTIALLY_DISPENSED, rx.getStatus());
        assertEquals(80, items.get(0).getAmount());
        pharmacy.addStock("M1", 10);
        pharmacy.dispense(rx, new int[]{5});
        assertEquals(PrescriptionStatus.DISPENSED, rx.getStatus());
    }
    @Test void discountAndPartialPayment() {
        Invoice inv = billing.createInvoice(ap);
        billing.addItems(ap, java.util.Collections.singletonList(new InvoiceItem("Medication", 80)));
        billing.applyDiscount(inv, 10);
        assertEquals(522, inv.getTotal());
        billing.recordPayment(inv, 200, "Cash");
        assertEquals(InvoiceStatus.PARTIALLY_PAID, inv.getStatus());
        assertEquals(322, inv.getBalance());
        billing.recordPayment(inv, 322, "Card");
        assertEquals(InvoiceStatus.PAID, inv.getStatus());
    }
    @Test void fixedDiscountDecorator() {
        Invoice inv = billing.createInvoice(ap);
        billing.applyFixedDiscount(inv, 100);
        assertEquals(400, inv.getTotal());
    }

    // ---- invalid ----
    @Test void dispenseMoreThanStockFailsAndChangesNothing() {
        assertThrows(OutOfStockException.class, () -> pharmacy.dispense(rx, new int[]{11}));
        assertEquals(10, para.getStock());
        assertEquals(PrescriptionStatus.PENDING, rx.getStatus());
    }
    @Test void dispenseInvalidQuantities() {
        assertThrows(ValidationException.class, () -> pharmacy.dispense(rx, new int[]{-1}));
        assertThrows(ValidationException.class, () -> pharmacy.dispense(rx, new int[]{16}));
        assertThrows(ValidationException.class, () -> pharmacy.dispense(rx, new int[]{0}));
        assertThrows(ValidationException.class, () -> pharmacy.dispense(rx, new int[]{1, 2}));
    }
    @Test void invalidPayments() {
        Invoice inv = billing.createInvoice(ap);
        assertThrows(ValidationException.class, () -> billing.recordPayment(inv, 0, "Cash"));
        assertThrows(ValidationException.class, () -> billing.recordPayment(inv, -10, "Cash"));
        assertThrows(ValidationException.class, () -> billing.recordPayment(inv, 500.01, "Cash"));
        assertThrows(ValidationException.class, () -> billing.recordPayment(inv, Double.NaN, "Cash"));
        assertThrows(ValidationException.class, () -> billing.recordPayment(inv, 10, " "));
        assertEquals(InvoiceStatus.UNPAID, inv.getStatus());
    }
    @Test void paidInvoiceIsClosed() {
        Invoice inv = billing.createInvoice(ap);
        billing.recordPayment(inv, 500, "Cash");
        assertThrows(ValidationException.class, () -> billing.recordPayment(inv, 1, "Cash"));
        assertThrows(ValidationException.class, () -> inv.addItem(new InvoiceItem("x", 1)));
        assertThrows(ValidationException.class, () -> billing.applyDiscount(inv, 5));
        assertNotSame(inv, billing.addItems(ap, java.util.Collections.singletonList(new InvoiceItem("Extra", 50))));
    }
    @Test void builderRejectsIncompletePrescription() {
        assertThrows(ValidationException.class, () -> new PrescriptionBuilder().setId("X").setAppointment(ap).build());
    }
    @Test void invoiceBuilderAssemblesOptionalItemsAndDiscount() {
        Invoice inv = new InvoiceBuilder().setId("INV-B").setAppointment(ap)
                .addItem(new InvoiceItem("Consultation", 500))
                .addItem(new InvoiceItem("Medicine", 100))
                .setDiscountPercent(10).build();
        assertEquals(2, inv.getItems().size());
        assertEquals(540, inv.getTotal());
    }
    @Test void rejectOnlyWhenPending() {
        assertThrows(ValidationException.class, () -> rx.reject(" "));
        rx.reject("Allergy");
        assertEquals(PrescriptionStatus.REJECTED, rx.getStatus());
        assertThrows(ValidationException.class, () -> pharmacy.dispense(rx, new int[]{1}));
    }

    // ---- boundaries ----
    @Test void discountBoundaries() {
        Invoice inv = billing.createInvoice(ap);
        billing.applyDiscount(inv, 0);
        billing.applyDiscount(inv, 100);
        assertEquals(0, inv.getTotal());
        assertEquals(InvoiceStatus.PAID, inv.getStatus());     // free invoice is settled
    }
    @Test void discountOutOfRange() {
        Invoice inv = billing.createInvoice(ap);
        assertThrows(ValidationException.class, () -> billing.applyDiscount(inv, -0.01));
        assertThrows(ValidationException.class, () -> billing.applyDiscount(inv, 100.01));
    }
    @Test void exactBalancePaymentAllowed() {
        Invoice inv = billing.createInvoice(ap);
        billing.recordPayment(inv, 499.99, "Cash");
        billing.recordPayment(inv, 0.01, "Cash");
        assertEquals(InvoiceStatus.PAID, inv.getStatus());
    }
    @Test void lowStockThreshold() {
        assertFalse(para.isLowStock());
        para.removeStock(7);                 // stock 3 == minStock
        assertTrue(para.isLowStock());
        para.removeStock(3);
        assertTrue(para.isOutOfStock());
        assertThrows(OutOfStockException.class, () -> para.removeStock(1));
    }
    @Test void temperatureBoundaries() {
        assertDoesNotThrow(() -> new MedicalRecord("R1", ap, "", 30.0, "120/80", "Flu", ""));
        assertDoesNotThrow(() -> new MedicalRecord("R2", ap, "", 45.0, "", "Flu", ""));
        assertThrows(ValidationException.class, () -> new MedicalRecord("R3", ap, "", 29.9, "", "Flu", ""));
        assertThrows(ValidationException.class, () -> new MedicalRecord("R4", ap, "", 45.1, "", "Flu", ""));
        assertThrows(ValidationException.class, () -> new MedicalRecord("R5", ap, "", 37, "12080", "Flu", ""));
    }
    @Test void historyIsPerPatientAndNoDuplicateRecordPerAppointment() {
        RecordManager rm = new RecordManager();
        rm.addRecord(new MedicalRecord("R1", ap, "", 37, "", "Flu", ""));
        assertEquals(1, rm.getHistory(pt).size());
        assertEquals(0, rm.getHistory(new Patient("P2", "Omar")).size());
        assertThrows(ValidationException.class, () -> rm.addRecord(new MedicalRecord("R2", ap, "", 37, "", "Cold", "")));
    }
    @Test void revenueRange() {
        Invoice inv = billing.createInvoice(ap);
        billing.recordPayment(inv, 100, "Cash");
        assertEquals(100, billing.getRevenue(LocalDate.now(), LocalDate.now()));
        assertEquals(0, billing.getRevenue(LocalDate.now().minusDays(5), LocalDate.now().minusDays(1)));
        assertThrows(ValidationException.class, () -> billing.getRevenue(LocalDate.now(), LocalDate.now().minusDays(1)));
    }
}
