package service;

import java.util.Properties;
import exception.DataStorageException;

/** Stores application settings (mess name, currency symbol) in settings.properties. */
public class SettingsService {
    private static final String FILE = "settings.properties";
    private String messName = "My Bachelor Mess";
    private String currency = "\u09F3";

    public void load() throws DataStorageException {
        Properties p = DataStore.readProps(FILE);
        messName = p.getProperty("messName", messName);
        currency = p.getProperty("currency", currency);
    }

    public void save() throws DataStorageException {
        Properties p = new Properties();
        p.setProperty("messName", messName);
        p.setProperty("currency", currency);
        DataStore.writeProps(FILE, p);
    }

    public String getMessName() { return messName; }
    public String getCurrency() { return currency; }
    public void setMessName(String n) { if (n != null && !n.trim().isEmpty()) messName = n.trim(); }
    public void setCurrency(String c) { if (c != null && !c.trim().isEmpty()) currency = c.trim(); }
}
