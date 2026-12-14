package service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import exception.*;
import model.MealRecord;

/** Business logic for daily meal records. Contains several OVERLOADED getTotalMeals(...) methods. */
public class MealService extends BaseService<MealRecord> {

    public MealService() { super("meals.dat"); }

    @Override
    protected MealRecord parse(String[] f) throws EFWBException {
        try {
            return new MealRecord(f[0], LocalDate.parse(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]), Integer.parseInt(f[4]));
        } catch (NumberFormatException e) {
            throw new InvalidMealException("Corrupt meal record.");
        }
    }

    public MealRecord getRecord(String memberId, LocalDate date) {
        for (MealRecord r : items)
            if (r.getMemberId().equals(memberId) && r.getDate().equals(date)) return r;
        return null;
    }

    public void saveRecord(MealRecord r) throws DataStorageException {
        upsert(r);
        save();
    }

    /** Overloaded: save many records with a single file write. */
    public void saveRecords(List<MealRecord> records) throws DataStorageException {
        for (MealRecord r : records) upsert(r);
        save();
    }

    private void upsert(MealRecord r) {
        items.removeIf(x -> x.getMemberId().equals(r.getMemberId()) && x.getDate().equals(r.getDate()));
        if (r.getTotal() > 0) items.add(r);
    }

    public void removeByMember(String memberId) throws DataStorageException {
        if (items.removeIf(r -> r.getMemberId().equals(memberId))) save();
    }

    // ---- overloaded totals ----
    public int getTotalMeals(LocalDate date) {
        int t = 0;
        for (MealRecord r : items) if (r.getDate().equals(date)) t += r.getTotal();
        return t;
    }

    public int getTotalMeals(YearMonth month) {
        int t = 0;
        for (MealRecord r : items) if (YearMonth.from(r.getDate()).equals(month)) t += r.getTotal();
        return t;
    }

    public int getTotalMeals(String memberId, YearMonth month) {
        int t = 0;
        for (MealRecord r : items)
            if (r.getMemberId().equals(memberId) && YearMonth.from(r.getDate()).equals(month)) t += r.getTotal();
        return t;
    }

    /** @return {breakfast, lunch, dinner} totals for the month. */
    public int[] getSlotTotals(YearMonth month) {
        int[] t = new int[3];
        for (MealRecord r : items) {
            if (!YearMonth.from(r.getDate()).equals(month)) continue;
            t[0] += r.getBreakfast();
            t[1] += r.getLunch();
            t[2] += r.getDinner();
        }
        return t;
    }

    public boolean hasRecordsOn(LocalDate date) {
        for (MealRecord r : items) if (r.getDate().equals(date)) return true;
        return false;
    }
}
