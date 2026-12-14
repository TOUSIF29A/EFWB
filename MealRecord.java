package model;

import java.time.LocalDate;
import exception.InvalidMealException;

/** The meals one member ate on one day (breakfast, lunch, dinner). */
public class MealRecord implements Storable {
    public static final int MAX_PER_SLOT = 5;

    private final String memberId;
    private final LocalDate date;
    private int breakfast, lunch, dinner;

    /** Overloaded constructor: an empty record (all zero). */
    public MealRecord(String memberId, LocalDate date) {
        this.memberId = memberId;
        this.date = date;
    }

    public MealRecord(String memberId, LocalDate date, int breakfast, int lunch, int dinner) throws InvalidMealException {
        this(memberId, date);
        setMeals(breakfast, lunch, dinner);
    }

    public void setMeals(int b, int l, int d) throws InvalidMealException {
        check(b, "Breakfast");
        check(l, "Lunch");
        check(d, "Dinner");
        this.breakfast = b;
        this.lunch = l;
        this.dinner = d;
    }

    private static void check(int v, String slot) throws InvalidMealException {
        if (v < 0 || v > MAX_PER_SLOT)
            throw new InvalidMealException(slot + " meals must be between 0 and " + MAX_PER_SLOT + " (got " + v + ").");
    }

    public String getMemberId() { return memberId; }
    public LocalDate getDate() { return date; }
    public int getBreakfast() { return breakfast; }
    public int getLunch() { return lunch; }
    public int getDinner() { return dinner; }
    public int getTotal() { return breakfast + lunch + dinner; }

    @Override
    public String[] toFields() {
        return new String[] { memberId, date.toString(), String.valueOf(breakfast), String.valueOf(lunch), String.valueOf(dinner) };
    }
}
