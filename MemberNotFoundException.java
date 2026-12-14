package exception;

/** Raised when a member id does not exist. */
public class MemberNotFoundException extends EFWBException {
    private static final long serialVersionUID = 1L;

    public MemberNotFoundException(String message) { super(message); }
}
