package service;

import java.time.LocalDate;
import java.util.*;
import exception.EFWBException;
import model.*;

/** Fills the mess with realistic sample data so the dashboard can be explored immediately. */
public final class DemoData {
    private DemoData() { }

    public static void populate(MessService mess) throws EFWBException {
        LocalDate today = LocalDate.now();
        LocalDate first = today.withDayOfMonth(1);
        String[][] people = {
            { "Rahim Uddin", "01712345601" }, { "Karim Hossain", "01819876502" }, { "Sakib Ahmed", "01911223303" },
            { "Tanvir Hasan", "01555667704" }, { "Mehedi Hasan", "01688990005" }, { "Arif Chowdhury", "01311445506" } };
        List<Member> members = new ArrayList<>();
        for (String[] p : people) members.add(mess.getMembers().addMember(p[0], p[1], first.minusMonths(3)));

        Random rnd = new Random(2026);
        List<MealRecord> meals = new ArrayList<>();
        for (LocalDate d = first; !d.isAfter(today); d = d.plusDays(1))
            for (Member m : members) {
                int b = rnd.nextInt(100) < 55 ? 1 : 0, l = rnd.nextInt(100) < 92 ? 1 : 0, n = rnd.nextInt(100) < 96 ? 1 : 0;
                meals.add(new MealRecord(m.getId(), d, b, l, n));
            }
        mess.getMeals().saveRecords(meals);

        Object[][] bazar = {
            { "Miniket Rice", 10.0, "kg", 72.0 }, { "Broiler Chicken", 3.0, "kg", 190.0 }, { "Eggs", 3.0, "dozen", 140.0 },
            { "Rui Fish", 3.5, "kg", 320.0 }, { "Potato", 6.0, "kg", 45.0 }, { "Onion", 4.0, "kg", 80.0 },
            { "Soybean Oil", 3.0, "litre", 190.0 }, { "Red Lentil (Masur Dal)", 3.0, "kg", 130.0 },
            { "Mixed Vegetables", 5.0, "kg", 60.0 }, { "Beef", 2.0, "kg", 780.0 }, { "Green Chili", 0.5, "kg", 200.0 },
            { "Hilsa Fish", 1.5, "kg", 1500.0 } };
        int day = 0, k = 0;
        while (day < today.getDayOfMonth() && k < bazar.length) {
            Object[] b = bazar[k];
            Member buyer = members.get(k % members.size());
            mess.getExpenses().addBazar(first.plusDays(day), buyer.getName(), (String) b[0], (Double) b[1], (String) b[2], (Double) b[3]);
            day += 1 + (k % 2);
            k++;
        }
        int billDay = Math.min(today.getDayOfMonth(), 5);
        LocalDate billDate = first.plusDays(billDay - 1);
        mess.getExpenses().addUtility(billDate, members.get(0).getName(), "Wi-Fi", 600, "Monthly broadband");
        mess.getExpenses().addUtility(billDate, members.get(1).getName(), "Maid (Khala)", 1800, "");
        mess.getExpenses().addUtility(billDate, members.get(2).getName(), "Gas", 1050, "Cylinder refill");
        mess.getExpenses().addOther(billDate, members.get(3).getName(), "Cleaning supplies", 360);

        double[] amounts = { 3000, 4000, 3500, 2500, 3000, 3500 };
        String[] methods = { "Cash", "bKash", "Nagad", "Cash", "bKash", "Rocket" };
        for (int i = 0; i < members.size(); i++) {
            mess.getDeposits().addDeposit(members.get(i).getId(), first.plusDays(Math.min(i, today.getDayOfMonth() - 1)),
                    amounts[i], methods[i], "Monthly contribution");
        }
        if (today.getDayOfMonth() >= 8) {
            mess.getDeposits().addDeposit(members.get(1).getId(), first.plusDays(7), 1500, "bKash", "Top-up");
            mess.getDeposits().addDeposit(members.get(4).getId(), first.plusDays(7), 1000, "Cash", "Top-up");
        }

        mess.getInventory().addItem("Miniket Rice", 18, "kg", 10);
        mess.getInventory().addItem("Red Lentil (Masur Dal)", 2, "kg", 3);
        mess.getInventory().addItem("Soybean Oil", 0, "litre", 2);
        mess.getInventory().addItem("Eggs", 24, "piece", 12);
        mess.getInventory().addItem("Potato", 8, "kg", 5);
        mess.getInventory().addItem("Onion", 4, "kg", 3);
        mess.getInventory().addItem("Salt", 1, "kg", 1);
        mess.getInventory().addItem("Sugar", 3, "kg", 2);
        mess.getInventory().addItem("Turmeric Powder", 0.4, "kg", 0.25);
    }
}
