package model;

import java.time.LocalDate;
import exception.InvalidExpenseException;

/** Shared monthly bills: electricity, gas, Wi-Fi, maid (khala), water... */
public class UtilityExpense extends Expense {
    private final String utilityType;
    private final double amount;
    private final String note;

    public UtilityExpense(String id, LocalDate date, String paidBy, String utilityType, double amount, String note)
            throws InvalidExpenseException {
        super(id, date, paidBy);
        this.utilityType = requireText(utilityType, "Utility type");
        requirePositive(amount, "Amount");
        this.amount = amount;
        this.note = (note == null) ? "" : note.trim();
    }

    /** Overloaded constructor without a note. */
    public UtilityExpense(String id, LocalDate date, String paidBy, String utilityType, double amount)
            throws InvalidExpenseException {
        this(id, date, paidBy, utilityType, amount, "");
    }

    public String getUtilityType() { return utilityType; }
    public String getNote() { return note; }

    @Override public String getCategory() { return "Utility"; }
    @Override public String getDescription() { return note.isEmpty() ? utilityType : utilityType + " - " + note; }
    @Override public double getTotalCost() { return amount; }
    @Override protected String[] extraFields() {
        return new String[] { utilityType, String.valueOf(amount), note };
    }
}
