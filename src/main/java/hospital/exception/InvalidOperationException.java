package hospital.exception;

/** An action is not allowed in the object's current state. */
public class InvalidOperationException extends HospitalException {
    private static final long serialVersionUID = 1L;
    public InvalidOperationException(String message) { super(message); }
}
