package hospital.model;
import java.io.Serializable;
/** STUB - Member 2 owns the real one. */
public class Appointment implements Serializable {
    private final String id; private final Patient patient; private final Doctor doctor;
    public Appointment(String id, Patient p, Doctor d) { this.id = id; this.patient = p; this.doctor = d; }
    public String getId() { return id; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
}
