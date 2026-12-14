package service;

import java.util.*;
import java.util.stream.Collectors;
import exception.*;
import model.*;

/** Business logic for pantry stock. */
public class InventoryService extends BaseService<InventoryItem> {

    public InventoryService() { super("inventory.dat"); }

    @Override
    protected InventoryItem parse(String[] f) throws EFWBException {
        try {
            return new InventoryItem(f[0], f[1], Double.parseDouble(f[2]), f[3], Double.parseDouble(f[4]));
        } catch (NumberFormatException e) {
            throw new ValidationException("Corrupt inventory record.");
        }
    }

    public InventoryItem findByName(String name) {
        for (InventoryItem i : items) if (i.getName().equalsIgnoreCase(name == null ? "" : name.trim())) return i;
        return null;
    }

    public InventoryItem addItem(String name, double qty, String unit, double min) throws EFWBException {
        if (findByName(name) != null) throw new ValidationException("'" + name.trim() + "' is already in the inventory.");
        InventoryItem item = new InventoryItem(nextId("I", items.stream().map(InventoryItem::getId).collect(Collectors.toList())),
                name, qty, unit, min);
        items.add(item);
        save();
        return item;
    }

    public void updateItem(String id, String name, double qty, String unit, double min) throws EFWBException {
        InventoryItem item = byId(id);
        InventoryItem other = findByName(name);
        if (other != null && other != item) throw new ValidationException("Another item already uses that name.");
        item.setName(name);
        item.setQuantity(qty);
        item.setUnit(unit);
        item.setMinStock(min);
        save();
    }

    public void addStock(String id, double amount) throws EFWBException { byId(id).addStock(amount); save(); }
    public void useStock(String id, double amount) throws EFWBException { byId(id).consume(amount); save(); }

    public boolean remove(String id) throws DataStorageException {
        boolean removed = items.removeIf(i -> i.getId().equals(id));
        if (removed) save();
        return removed;
    }

    /** Called when something is bought at the bazar: increase stock, or create the item. */
    public void restock(String name, double qty, String unit) throws EFWBException {
        InventoryItem existing = findByName(name);
        if (existing != null) { existing.addStock(qty); save(); }
        else addItem(name, qty, unit, 0);
    }

    public List<InventoryItem> getAlerts() {
        return items.stream().filter(i -> i.getStatus() != StockStatus.IN_STOCK).collect(Collectors.toList());
    }

    private InventoryItem byId(String id) throws ValidationException {
        for (InventoryItem i : items) if (i.getId().equals(id)) return i;
        throw new ValidationException("Inventory item not found.");
    }
}
