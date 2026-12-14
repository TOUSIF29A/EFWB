package service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;
import exception.*;
import model.*;

/** Business logic for bazar / utility / other expenses (polymorphic list of Expense). */
public class ExpenseService extends BaseService<Expense> {

    public ExpenseService() { super("expenses.dat"); }

    @Override
    protected Expense parse(String[] f) throws EFWBException {
        LocalDate d = LocalDate.parse(f[2]);
        try {
            switch (f[0]) {
                case "BazarExpense":
                    return new BazarExpense(f[1], d, f[3], f[4], Double.parseDouble(f[5]), f[6], Double.parseDouble(f[7]));
                case "UtilityExpense":
                    return new UtilityExpense(f[1], d, f[3], f[4], Double.parseDouble(f[5]), f[6]);
                case "OtherExpense":
                    return new OtherExpense(f[1], d, f[3], f[4], Double.parseDouble(f[5]));
                default:
                    throw new DataStorageException("Unknown expense type: " + f[0]);
            }
        } catch (NumberFormatException e) {
            throw new InvalidExpenseException("Corrupt expense record.");
        }
    }

    private String newId() {
        return nextId("E", items.stream().map(Expense::getId).collect(Collectors.toList()));
    }

    public BazarExpense addBazar(LocalDate date, String paidBy, String item, double qty, String unit, double price)
            throws EFWBException {
        BazarExpense e = new BazarExpense(newId(), date, paidBy, item, qty, unit, price);
        items.add(e);
        save();
        return e;
    }

    public UtilityExpense addUtility(LocalDate date, String paidBy, String type, double amount, String note) throws EFWBException {
        UtilityExpense e = new UtilityExpense(newId(), date, paidBy, type, amount, note);
        items.add(e);
        save();
        return e;
    }

    public OtherExpense addOther(LocalDate date, String paidBy, String title, double amount) throws EFWBException {
        OtherExpense e = new OtherExpense(newId(), date, paidBy, title, amount);
        items.add(e);
        save();
        return e;
    }

    public boolean remove(String id) throws DataStorageException {
        boolean removed = items.removeIf(e -> e.getId().equals(id));
        if (removed) save();
        return removed;
    }

    private static final Comparator<Expense> NEWEST_FIRST =
            Comparator.comparing(Expense::getDate).thenComparing(Expense::getId).reversed();

    public List<Expense> getByMonth(YearMonth month) {
        return items.stream().filter(e -> YearMonth.from(e.getDate()).equals(month)).sorted(NEWEST_FIRST).collect(Collectors.toList());
    }

    public List<Expense> getRecent(String category, int n) {
        return items.stream().filter(e -> e.getCategory().equals(category)).sorted(NEWEST_FIRST).limit(n).collect(Collectors.toList());
    }

    /** Overloaded: total of everything in the month. */
    public double getTotal(YearMonth month) {
        double t = 0;
        for (Expense e : items) if (YearMonth.from(e.getDate()).equals(month)) t += e.getTotalCost();
        return t;
    }

    /** Overloaded: total of one category ("Bazar", "Utility", "Other") in the month. */
    public double getTotal(YearMonth month, String category) {
        double t = 0;
        for (Expense e : items)
            if (e.getCategory().equals(category) && YearMonth.from(e.getDate()).equals(month)) t += e.getTotalCost();
        return t;
    }

    public double[] getDailyTotals(YearMonth month) {
        double[] days = new double[month.lengthOfMonth()];
        for (Expense e : items)
            if (YearMonth.from(e.getDate()).equals(month)) days[e.getDate().getDayOfMonth() - 1] += e.getTotalCost();
        return days;
    }
}
