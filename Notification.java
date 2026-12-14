package service;

/** A short alert shown under the bell icon. */
public class Notification {
    public enum Level { INFO, WARNING, DANGER }

    private final Level level;
    private final String text;

    public Notification(Level level, String text) { this.level = level; this.text = text; }

    public Level getLevel() { return level; }
    public String getText() { return text; }
}
