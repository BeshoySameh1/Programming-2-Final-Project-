package com.careflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careflow.manager.PharmacyManager;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Medicine;
import com.careflow.model.Patient;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionBuilder;
import com.careflow.model.PrescriptionItem;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class PharmacyObserverTest {
    @Test void exactRemainingStockTriggersLowStockObserverOnce() {
        Medicine medicine = new Medicine("M-1", "Bandage", 4, 5, 0);
        Appointment appointment = new Appointment("A-1", new Patient("P-1", "Mona"),
                new Doctor("D-1", "Dr Ahmed", 200), LocalDateTime.now().plusDays(1));
        Prescription prescription = new PrescriptionBuilder()
                .setId("RX-1").setAppointment(appointment)
                .addItem(new PrescriptionItem(medicine, "1", "daily", 5, 5)).build();
        PharmacyManager pharmacy = new PharmacyManager(java.util.Collections.singletonList(medicine));
        AtomicInteger alerts = new AtomicInteger();
        pharmacy.addLowStockObserver(item -> {
            assertEquals("M-1", item.getId());
            alerts.incrementAndGet();
        });

        pharmacy.dispense(prescription, new int[] {5});

        assertEquals(0, medicine.getStock());
        assertTrue(medicine.isOutOfStock());
        assertEquals(1, alerts.get());
    }
}
