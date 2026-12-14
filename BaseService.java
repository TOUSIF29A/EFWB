package service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import exception.DataStorageException;
import exception.EFWBException;
import model.Storable;

/**
 * ABSTRACT generic service: owns an ArrayList of records and knows how to load/save it.
 * Concrete services (members, meals, ...) INHERIT this and only describe how to parse a line.
 */
public abstract class BaseService<T extends Storable> {
    protected final ArrayList<T> items = new ArrayList<>();
    private final String fileName;

    protected BaseService(String fileName) { this.fileName = fileName; }

    /** Turn one file line (already split into fields) into a model object. */
    protected abstract T parse(String[] fields) throws EFWBException;

    public void load() throws DataStorageException {
        items.clear();
        for (String line : DataStore.readLines(fileName)) {
            if (line.trim().isEmpty()) continue;
            try {
                items.add(parse(DataStore.split(line)));
            } catch (EFWBException | RuntimeException e) {
                System.err.println("Skipped corrupt record in " + fileName + ": " + e.getMessage());
            }
        }
    }

    public void save() throws DataStorageException {
        List<String> lines = new ArrayList<>();
        for (T t : items) lines.add(DataStore.join(t.toFields()));
        DataStore.writeLines(fileName, lines);
    }

    public List<T> getAll() { return new ArrayList<>(items); }
    public int size() { return items.size(); }

    public void clear() throws DataStorageException {
        items.clear();
        save();
    }

    protected static String nextId(String prefix, Collection<String> existing) {
        int max = 0;
        for (String id : existing) {
            if (id != null && id.startsWith(prefix)) {
                try { max = Math.max(max, Integer.parseInt(id.substring(prefix.length()))); }
                catch (NumberFormatException ignored) { }
            }
        }
        return prefix + String.format("%03d", max + 1);
    }
}
