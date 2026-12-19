package hospital.model;
import java.io.Serializable;
/** STUB - Member 1 owns the real one. */
public class Doctor implements Serializable {
    private final String id, name; private final double fee;
    public Doctor(String id, String name, double fee) { this.id = id; this.name = name; this.fee = fee; }
    public String getId() { return id; }
    public String getName() { return name; }
    public double getFee() { return fee; }
}
