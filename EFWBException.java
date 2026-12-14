package exception;

/** Base class of every checked exception thrown by the EFWB application. */
public class EFWBException extends Exception {
    private static final long serialVersionUID = 1L;

    public EFWBException(String message) { super(message); }

    public EFWBException(String message, Throwable cause) { super(message, cause); }
}
