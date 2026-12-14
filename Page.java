package ui;

import java.awt.BorderLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import exception.EFWBException;
import service.MessService;
import ui.components.Toast;

/** ABSTRACT base class of every screen: title, subtitle and a refresh() that reloads data from the services. */
public abstract class Page extends JPanel {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    protected final MessService mess;
    protected final AppShell app;

    protected Page(MessService mess, AppShell app) {
        super(new BorderLayout());
        this.mess = mess;
        this.app = app;
        setOpaque(false);
    }

    public abstract String getTitle();
    public abstract String getSubtitle();
    /** Re-read everything from the services and repaint. */
    public abstract void refresh();

    /** Call after any data change: refreshes header badges and this page. */
    protected void changed() { app.dataChanged(); }
    protected void fail(EFWBException e) { app.toast(e.getMessage(), Toast.Kind.ERROR); }
    protected Window window() { return SwingUtilities.getWindowAncestor(this); }
    protected static String fmt(LocalDate d) { return d.format(DATE); }
}
