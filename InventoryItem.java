package model;

import exception.InsufficientStockException;
import exception.ValidationException;

/** A pantry item with a minimum-stock alert level. */
public class InventoryItem implements Storable {
    private final String id;
    private String name;
    private double quantity;
    private String unit;
    private double minStock;

    public InventoryItem(String id, String name, double quantity, String unit, double minStock) throws ValidationException {
        this.id = id;
        setName(name);
        setQuantity(quantity);
        setUnit(unit);
        setMinStock(minStock);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public double getMinStock() { return minStock; }

    public void setName(String n) throws ValidationException {
        if (n == null || n.trim().isEmpty()) throw new ValidationException("Item name cannot be empty.");
        this.name = n.trim();
    }
    public void setUnit(String u) throws ValidationException {
        if (u == null || u.trim().isEmpty()) throw new ValidationException("Unit cannot be empty.");
        this.unit = u.trim();
    }
    public void setQuantity(double q) throws ValidationException {
        if (Double.isNaN(q) || q < 0) throw new ValidationException("Quantity cannot be negative.");
        this.quantity = q;
    }
    public void setMinStock(double m) throws ValidationException {
        if (Double.isNaN(m) || m < 0) throw new ValidationException("Minimum stock cannot be negative.");
        this.minStock = m;
    }

    public void addStock(double amount) throws ValidationException {
        if (Double.isNaN(amount) || amount <= 0) throw new ValidationException("Amount to add must be greater than zero.");
        quantity += amount;
    }

    public void consume(double amount) throws ValidationException {
        if (Double.isNaN(amount) || amount <= 0) throw new ValidationException("Amount to use must be greater than zero.");
        if (amount > quantity)
            throw new InsufficientStockException("Only " + quantity + " " + unit + " of " + name + " available.");
        quantity -= amount;
    }

    public StockStatus getStatus() {
        if (quantity <= 0) return StockStatus.OUT_OF_STOCK;
        if (quantity <= minStock) return StockStatus.LOW_STOCK;
        return StockStatus.IN_STOCK;
    }

    @Override
    public String[] toFields() {
        return new String[] { id, name, String.valueOf(quantity), unit, String.valueOf(minStock) };
    }

    @Override
    public String toString() { return name + " (" + quantity + " " + unit + ")"; }
}
