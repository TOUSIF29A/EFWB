package exception;

/** Raised when user input or model data fails validation. */
public class ValidationException extends EFWBException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) { super(message); }
}
