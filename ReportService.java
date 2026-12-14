package service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.TextStyle;
import java.util.Locale;
import exception.DataStorageException;

/** Builds and exports the plain-text monthly report. */
public final class ReportService {
    private ReportService() { }

    private static String rep(char c, int n) { StringBuilder b = new StringBuilder(); for (int i = 0; i < n; i++) b.append(c); return b.toString(); }
    private static String money(String cur, double v) { return cur + String.format(Locale.US, "%,.2f", v); }

    public static String buildReport(String messName, String cur, MonthlySummary s) {
        StringBuilder b = new StringBuilder();
        String title = s.getMonth().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + s.getMonth().getYear();
        b.append(rep('=', 72)).append('\n');
        b.append("  EAT FOOD WITH BROTHERHOOD (EFWB)  -  Together We Eat, Together We Manage.\n");
        b.append("  Monthly Report: ").append(title).append("   |   Mess: ").append(messName).append('\n');
        b.append(rep('=', 72)).append("\n\n");
        b.append(String.format("  %-34s %s%n", "Bazar (meal) expenses", money(cur, s.getBazarTotal())));
        b.append(String.format("  %-34s %s%n", "Utility bills", money(cur, s.getUtilityTotal())));
        b.append(String.format("  %-34s %s%n", "Other expenses", money(cur, s.getOtherTotal())));
        b.append(String.format("  %-34s %s%n", "TOTAL EXPENSES", money(cur, s.getTotalExpenses())));
        b.append(String.format("  %-34s %s%n", "TOTAL DEPOSITS", money(cur, s.getTotalDeposits())));
        b.append(String.format("  %-34s %s%n", "MESS BALANCE", money(cur, s.getBalance())));
        b.append(String.format("  %-34s %d%n", "Total meals", s.getMonthMeals()));
        b.append(String.format("  %-34s %s%n", "Meal rate (bazar / meals)", money(cur, s.getMealRate())));
        b.append(String.format("  %-34s %s%n%n", "Shared cost per member", money(cur, s.getSharedCostPerMember())));
        b.append(rep('-', 72)).append('\n');
        b.append(String.format("  %-18s %6s %12s %12s %12s %12s%n", "Member", "Meals", "Deposit", "Meal cost", "Shared", "Balance"));
        b.append(rep('-', 72)).append('\n');
        for (MemberStatement m : s.getStatements())
            b.append(String.format("  %-18s %6d %12.2f %12.2f %12.2f %12.2f%n", m.getMember().getName(), m.getMeals(),
                    m.getDeposit(), m.getMealCost(), m.getSharedCost(), m.getBalance()));
        b.append(rep('-', 72)).append('\n');
        b.append("  Balance = Deposit - (Meals x Meal Rate) - Shared Cost\n");
        return b.toString();
    }

    public static void export(Path file, String text) throws DataStorageException {
        try {
            Files.write(file, text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new DataStorageException("Could not export report: " + e.getMessage(), e);
        }
    }
}
