package exception;

/** Raised for deposits that are zero, negative or unrealistic. */
public class InvalidDepositException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InvalidDepositException(String message) { super(message); }
}
