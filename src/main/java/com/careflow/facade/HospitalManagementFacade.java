package com.careflow.facade;

import com.careflow.data.FileManager;
import com.careflow.data.HospitalData;

/**
 * Structural pattern: Facade.
 * Problem: GUI workflows span identity, appointments, queue, records, pharmacy and billing services.
 * Choice: one role-checking transactional entry point keeps screens from coordinating those managers;
 * the trade-off is that this class must stay organized as workflows grow.
 *
 * Pattern tag: Facade (Structural) - Facade (concrete workflows)
 */
public final class HospitalManagementFacade extends HospitalFacade {
    public HospitalManagementFacade(FileManager<HospitalData> store, HospitalData data) {
        super(store, data);
    }
}
