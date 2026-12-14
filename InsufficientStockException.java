package exception;

/** Raised when more stock is consumed than is available. */
public class InsufficientStockException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InsufficientStockException(String message) { super(message); }
}
