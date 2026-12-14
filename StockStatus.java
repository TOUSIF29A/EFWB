package model;

/** Stock level of an inventory item. */
public enum StockStatus {
    IN_STOCK("In Stock"), LOW_STOCK("Low Stock"), OUT_OF_STOCK("Out of Stock");

    private final String label;
    StockStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
