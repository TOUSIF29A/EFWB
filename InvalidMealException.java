package exception;

/** Raised for meal counts that are negative or unrealistically high. */
public class InvalidMealException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InvalidMealException(String message) { super(message); }
}
