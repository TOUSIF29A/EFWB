package service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;
import exception.*;
import model.*;

/**
 * FACADE over all services: the UI talks to this class only.
 * Holds every ArrayList-backed service and performs the mess accounting.
 */
public class MessService {
    private final MemberService members = new MemberService();
    private final MealService meals = new MealService();
    private final ExpenseService expenses = new ExpenseService();
    private final DepositService deposits = new DepositService();
    private final InventoryService inventory = new InventoryService();
    private final SettingsService settings = new SettingsService();

    public MemberService getMembers() { return members; }
    public MealService getMeals() { return meals; }
    public ExpenseService getExpenses() { return expenses; }
    public DepositService getDeposits() { return deposits; }
    public InventoryService getInventory() { return inventory; }
    public SettingsService getSettings() { return settings; }

    public void load() throws DataStorageException {
        settings.load();
        members.load();
        meals.load();
        expenses.load();
        deposits.load();
        inventory.load();
    }

    /** Overloaded: summary of the current month. */
    public MonthlySummary getSummary() { return getSummary(YearMonth.now()); }

    public MonthlySummary getSummary(YearMonth ym) {
        double bazar = expenses.getTotal(ym, "Bazar");
        double utility = expenses.getTotal(ym, "Utility");
        double other = expenses.getTotal(ym, "Other");
        int monthMeals = meals.getTotalMeals(ym);
        int n = members.size();
        double rate = monthMeals > 0 ? bazar / monthMeals : 0;
        double shared = n > 0 ? (utility + other) / n : 0;
        List<MemberStatement> list = new ArrayList<>();
        for (Member m : members.getAll())
            list.add(new MemberStatement(m, meals.getTotalMeals(m.getId(), ym), deposits.getTotal(m.getId(), ym), rate, shared));
        return new MonthlySummary(ym, n, meals.getTotalMeals(LocalDate.now()), monthMeals, bazar, utility, other,
                deposits.getTotal(ym), meals.getSlotTotals(ym), list);
    }

    /** Deletes a member together with all of their meals and deposits. */
    public void removeMember(String id) throws DataStorageException {
        members.removeMember(id);
        meals.removeByMember(id);
        deposits.removeByMember(id);
    }

    public List<Notification> getNotifications() {
        List<Notification> list = new ArrayList<>();
        for (InventoryItem i : inventory.getAlerts()) {
            if (i.getStatus() == StockStatus.OUT_OF_STOCK)
                list.add(new Notification(Notification.Level.DANGER, i.getName() + " is out of stock."));
            else
                list.add(new Notification(Notification.Level.WARNING, "Low stock: " + i.getName() + " (" + trim(i.getQuantity()) + " "
                        + i.getUnit() + " left, minimum " + trim(i.getMinStock()) + ")."));
        }
        if (members.size() > 0 && !meals.hasRecordsOn(LocalDate.now()))
            list.add(new Notification(Notification.Level.INFO, "Today's meals have not been recorded yet."));
        for (MemberStatement s : getSummary().getStatements())
            if (s.getBalance() < -0.005)
                list.add(new Notification(Notification.Level.WARNING, s.getMember().getName() + " owes the mess "
                        + settings.getCurrency() + String.format(Locale.US, "%,.2f", -s.getBalance()) + " this month."));
        return list;
    }

    private static String trim(double v) { return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v); }

    public void loadDemoData() throws EFWBException { DemoData.populate(this); }

    public void clearAll() throws DataStorageException {
        members.clear();
        meals.clear();
        expenses.clear();
        deposits.clear();
        inventory.clear();
    }

    /** Copies every data file into a time-stamped backup folder. */
    public Path backup() throws DataStorageException {
        Path src = DataStore.getDir();
        Path dst = src.resolve("backup_" + LocalDate.now() + "_" + java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HHmmss")));
        try {
            Files.createDirectories(dst);
            try (Stream<Path> files = Files.list(src)) {
                for (Path p : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator)
                    Files.copy(p, dst.resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new DataStorageException("Backup failed: " + e.getMessage(), e);
        }
        return dst;
    }
}
