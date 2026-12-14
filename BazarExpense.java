package model;

import java.time.LocalDate;
import exception.InvalidExpenseException;

/** Grocery / market purchase: item x quantity x unit price. */
public class BazarExpense extends Expense {
    private final String itemName;
    private final double quantity;
    private final String unit;
    private final double unitPrice;

    public BazarExpense(String id, LocalDate date, String paidBy, String itemName, double quantity, String unit, double unitPrice)
            throws InvalidExpenseException {
        super(id, date, paidBy);
        this.itemName = requireText(itemName, "Item name");
        requirePositive(quantity, "Quantity");
        requirePositive(unitPrice, "Price");
        this.quantity = quantity;
        this.unit = requireText(unit, "Unit");
        this.unitPrice = unitPrice;
    }

    /** Overloaded constructor: unit defaults to "piece". */
    public BazarExpense(String id, LocalDate date, String paidBy, String itemName, double quantity, double unitPrice)
            throws InvalidExpenseException {
        this(id, date, paidBy, itemName, quantity, "piece", unitPrice);
    }

    public String getItemName() { return itemName; }
    public double getQuantity() { return quantity; }
    public String getUnit() { return unit; }

    @Override public String getCategory() { return "Bazar"; }
    @Override public String getDescription() { return itemName; }
    @Override public double getTotalCost() { return quantity * unitPrice; }
    @Override public double getUnitPrice() { return unitPrice; }
    @Override public String getUnitText() { return unit; }
    @Override public String getQuantityText() {
        return quantity == Math.floor(quantity) ? String.valueOf((long) quantity) : String.valueOf(quantity);
    }
    @Override protected String[] extraFields() {
        return new String[] { itemName, String.valueOf(quantity), unit, String.valueOf(unitPrice) };
    }
}
