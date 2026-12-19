package hospital.model.state;

public class CompletedState extends AppointmentState {
    private static final long serialVersionUID = 1L;
    @Override public String getName() { return "COMPLETED"; }
}
