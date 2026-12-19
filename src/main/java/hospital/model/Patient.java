package hospital.model;
import java.io.Serializable;
/** STUB - Member 1 owns the real one. */
public class Patient implements Serializable {
    private final String id, name;
    public Patient(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
}
