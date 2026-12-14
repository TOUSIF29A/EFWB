package exception;

/** Raised when reading or writing the local data files fails. */
public class DataStorageException extends EFWBException {
    private static final long serialVersionUID = 1L;

    public DataStorageException(String message) { super(message); }

    public DataStorageException(String message, Throwable cause) { super(message, cause); }
}
