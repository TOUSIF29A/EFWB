package service;

import model.Member;

/** One member's account for one month: deposit - meal cost - shared cost = balance. */
public class MemberStatement {
    private final Member member;
    private final int meals;
    private final double deposit, mealCost, sharedCost;

    public MemberStatement(Member member, int meals, double deposit, double mealRate, double sharedCost) {
        this.member = member;
        this.meals = meals;
        this.deposit = deposit;
        this.mealCost = meals * mealRate;
        this.sharedCost = sharedCost;
    }

    public Member getMember() { return member; }
    public int getMeals() { return meals; }
    public double getDeposit() { return deposit; }
    public double getMealCost() { return mealCost; }
    public double getSharedCost() { return sharedCost; }
    public double getBalance() { return deposit - mealCost - sharedCost; }
}
