package service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;
import exception.*;
import model.Deposit;

/** Business logic for member deposits. */
public class DepositService extends BaseService<Deposit> {

    public DepositService() { super("deposits.dat"); }

    @Override
    protected Deposit parse(String[] f) throws EFWBException {
        try {
            return new Deposit(f[0], f[1], LocalDate.parse(f[2]), Double.parseDouble(f[3]), f[4], f[5]);
        } catch (NumberFormatException e) {
            throw new InvalidDepositException("Corrupt deposit record.");
        }
    }

    public Deposit addDeposit(String memberId, LocalDate date, double amount, String method, String note) throws EFWBException {
        Deposit d = new Deposit(nextId("D", items.stream().map(Deposit::getId).collect(Collectors.toList())),
                memberId, date, amount, method, note);
        items.add(d);
        save();
        return d;
    }

    public boolean remove(String id) throws DataStorageException {
        boolean removed = items.removeIf(d -> d.getId().equals(id));
        if (removed) save();
        return removed;
    }

    public void removeByMember(String memberId) throws DataStorageException {
        if (items.removeIf(d -> d.getMemberId().equals(memberId))) save();
    }

    private static final Comparator<Deposit> NEWEST_FIRST =
            Comparator.comparing(Deposit::getDate).thenComparing(Deposit::getId).reversed();

    public List<Deposit> getByMonth(YearMonth month) {
        return items.stream().filter(d -> YearMonth.from(d.getDate()).equals(month)).sorted(NEWEST_FIRST).collect(Collectors.toList());
    }

    public List<Deposit> getRecent(int n) {
        return items.stream().sorted(NEWEST_FIRST).limit(n).collect(Collectors.toList());
    }

    /** Overloaded: whole mess. */
    public double getTotal(YearMonth month) {
        double t = 0;
        for (Deposit d : items) if (YearMonth.from(d.getDate()).equals(month)) t += d.getAmount();
        return t;
    }

    /** Overloaded: one member. */
    public double getTotal(String memberId, YearMonth month) {
        double t = 0;
        for (Deposit d : items)
            if (d.getMemberId().equals(memberId) && YearMonth.from(d.getDate()).equals(month)) t += d.getAmount();
        return t;
    }
}
