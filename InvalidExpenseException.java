package exception;

/** Raised for invalid bazar, utility or other expense data. */
public class InvalidExpenseException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InvalidExpenseException(String message) { super(message); }
}
