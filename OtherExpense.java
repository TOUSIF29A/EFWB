package model;

import java.time.LocalDate;
import exception.InvalidExpenseException;

/** Any other shared cost that is neither bazar nor a utility bill. */
public class OtherExpense extends Expense {
    private final String title;
    private final double amount;

    public OtherExpense(String id, LocalDate date, String paidBy, String title, double amount) throws InvalidExpenseException {
        super(id, date, paidBy);
        this.title = requireText(title, "Title");
        requirePositive(amount, "Amount");
        this.amount = amount;
    }

    public String getTitle() { return title; }

    @Override public String getCategory() { return "Other"; }
    @Override public String getDescription() { return title; }
    @Override public double getTotalCost() { return amount; }
    @Override protected String[] extraFields() { return new String[] { title, String.valueOf(amount) }; }
}
