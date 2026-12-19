package hospital.model.state;

public class CancelledState extends AppointmentState {
    private static final long serialVersionUID = 1L;
    @Override public String getName() { return "CANCELLED"; }
}
