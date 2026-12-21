package com.careflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careflow.model.Patient;
import com.careflow.repository.FileGenericRepository;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileGenericRepositoryTest {
    @TempDir Path temp;

    @Test void genericRepositoryCreatesUpdatesReloadsAndDeletesByStableId() {
        Path file = temp.resolve("patients.dat");
        PatientRepository repository = new PatientRepository(file);
        repository.save(new Patient("P-1", "Mona"));
        repository.save(new Patient("P-1", "Mona Ali"));

        assertEquals(1, repository.findAll().size());
        assertEquals("Mona Ali", new PatientRepository(file).findById("P-1").orElseThrow().getName());
        assertTrue(repository.delete("P-1"));
        assertFalse(repository.delete("P-1"));
    }

    private static final class PatientRepository extends FileGenericRepository<Patient, String> {
        PatientRepository(Path file) { super(file); }
    }
}
