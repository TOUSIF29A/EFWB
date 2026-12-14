package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import exception.InvalidExpenseException;

/**
 * Abstract parent of every kind of mess expense.
 * Subclasses: {@link BazarExpense}, {@link UtilityExpense}, {@link OtherExpense}.
 * Uses the TEMPLATE METHOD idea: toFields() is final, subclasses supply extraFields().
 */
public abstract class Expense implements Storable {
    private final String id;
    private final LocalDate date;
    private final String paidBy;

    protected Expense(String id, LocalDate date, String paidBy) throws InvalidExpenseException {
        if (date == null) throw new InvalidExpenseException("Expense date is required.");
        this.id = id;
        this.date = date;
        this.paidBy = (paidBy == null) ? "" : paidBy.trim();
    }

    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getPaidBy() { return paidBy; }

    /** "Bazar", "Utility" or "Other". */
    public abstract String getCategory();
    public abstract String getDescription();
    public abstract double getTotalCost();
    protected abstract String[] extraFields();

    // Defaults that the bazar subclass OVERRIDES.
    public String getQuantityText() { return "-"; }
    public String getUnitText() { return "-"; }
    public double getUnitPrice() { return getTotalCost(); }

    @Override
    public final String[] toFields() {
        List<String> f = new ArrayList<>(Arrays.asList(getClass().getSimpleName(), id, date.toString(), paidBy));
        f.addAll(Arrays.asList(extraFields()));
        return f.toArray(new String[0]);
    }

    protected static void requirePositive(double v, String label) throws InvalidExpenseException {
        if (Double.isNaN(v) || Double.isInfinite(v) || v <= 0)
            throw new InvalidExpenseException(label + " must be greater than zero.");
    }

    protected static String requireText(String s, String label) throws InvalidExpenseException {
        if (s == null || s.trim().isEmpty()) throw new InvalidExpenseException(label + " cannot be empty.");
        return s.trim();
    }

    @Override
    public String toString() {
        return getCategory() + " | " + getDescription() + " | " + String.format("%.2f", getTotalCost());
    }
}
