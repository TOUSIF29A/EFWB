package service;

import java.time.YearMonth;
import java.util.List;

/** Read-only snapshot of the mess accounts for one month. */
public class MonthlySummary {
    private final YearMonth month;
    private final int memberCount, todayMeals, monthMeals;
    private final double bazar, utility, other, deposits;
    private final int[] slots;
    private final List<MemberStatement> statements;

    public MonthlySummary(YearMonth month, int memberCount, int todayMeals, int monthMeals, double bazar, double utility,
                          double other, double deposits, int[] slots, List<MemberStatement> statements) {
        this.month = month; this.memberCount = memberCount; this.todayMeals = todayMeals; this.monthMeals = monthMeals;
        this.bazar = bazar; this.utility = utility; this.other = other; this.deposits = deposits;
        this.slots = slots; this.statements = statements;
    }

    public YearMonth getMonth() { return month; }
    public int getMemberCount() { return memberCount; }
    public int getTodayMeals() { return todayMeals; }
    public int getMonthMeals() { return monthMeals; }
    public double getBazarTotal() { return bazar; }
    public double getUtilityTotal() { return utility; }
    public double getOtherTotal() { return other; }
    public double getTotalDeposits() { return deposits; }
    public int getBreakfastTotal() { return slots[0]; }
    public int getLunchTotal() { return slots[1]; }
    public int getDinnerTotal() { return slots[2]; }
    public List<MemberStatement> getStatements() { return statements; }

    public double getTotalExpenses() { return bazar + utility + other; }
    public double getBalance() { return deposits - getTotalExpenses(); }
    /** MEAL RATE = total bazar (meal) expenses / total meals. */
    public double getMealRate() { return monthMeals > 0 ? bazar / monthMeals : 0; }
    /** Utility + other costs are shared equally by all members. */
    public double getSharedCostPerMember() { return memberCount > 0 ? (utility + other) / memberCount : 0; }
}
