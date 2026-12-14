package model;

import java.time.LocalDate;
import exception.InvalidDepositException;

/** Money a member pays into the common mess fund. */
public class Deposit implements Storable {
    public static final double MAX_AMOUNT = 1_000_000;

    private final String id;
    private final String memberId;
    private final LocalDate date;
    private final double amount;
    private final String method;
    private final String note;

    public Deposit(String id, String memberId, LocalDate date, double amount, String method, String note)
            throws InvalidDepositException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0)
            throw new InvalidDepositException("Deposit amount must be greater than zero.");
        if (amount > MAX_AMOUNT)
            throw new InvalidDepositException("Deposit amount looks unrealistic (max " + (long) MAX_AMOUNT + ").");
        if (memberId == null || memberId.isEmpty()) throw new InvalidDepositException("Select a member for this deposit.");
        this.id = id;
        this.memberId = memberId;
        this.date = (date == null) ? LocalDate.now() : date;
        this.amount = amount;
        this.method = (method == null || method.isEmpty()) ? "Cash" : method;
        this.note = (note == null) ? "" : note.trim();
    }

    /** Overloaded constructor: cash deposit made today. */
    public Deposit(String id, String memberId, double amount) throws InvalidDepositException {
        this(id, memberId, LocalDate.now(), amount, "Cash", "");
    }

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public LocalDate getDate() { return date; }
    public double getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getNote() { return note; }

    @Override
    public String[] toFields() {
        return new String[] { id, memberId, date.toString(), String.valueOf(amount), method, note };
    }
}
