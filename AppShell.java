package ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import service.MessService;
import service.Notification;
import ui.components.*;
import ui.pages.*;

/** Main layout: sidebar + header + page area. Owns navigation between pages. */
public class AppShell extends JPanel {
    private final MessService mess;
    private final PageContainer container = new PageContainer();
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, SidebarButton> buttons = new LinkedHashMap<>();
    private final JLabel title = Ui.label("", Theme.heading(21), Theme.TEXT);
    private final JLabel subtitle = Ui.label("", Theme.body(12.5f), Theme.MUTED);
    private final IconButton bell = new IconButton(IconType.BELL, 20, Theme.EMERALD);
    private final Chip brand;
    private Page current;

    public AppShell(MessService mess) {
        super(new BorderLayout());
        this.mess = mess;
        Theme.setCurrency(mess.getSettings().getCurrency());
        brand = new Chip(mess.getSettings().getMessName(), null, true, Theme.MINT);

        String[][] menu = { { "dashboard", "Dashboard" }, { "members", "Members" }, { "meals", "Daily Meals" }, { "bazar", "Bazar Management" },
            { "payments", "Payments & Deposits" }, { "calculator", "Meal Calculator" }, { "inventory", "Inventory" },
            { "reports", "Monthly Reports" }, { "settings", "Settings" } };
        IconType[] icons = { IconType.DASHBOARD, IconType.MEMBERS, IconType.PLATE, IconType.BASKET, IconType.WALLET,
            IconType.CALCULATOR, IconType.BOX, IconType.REPORT, IconType.SETTINGS };
        for (int i = 0; i < menu.length; i++) {
            String key = menu[i][0];
            buttons.put(key, new SidebarButton(menu[i][1], icons[i], () -> navigate(key)));
        }
        add(buildSidebar(), BorderLayout.WEST);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BG);
        right.add(buildHeader(), BorderLayout.NORTH);
        right.add(container, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        register("dashboard", new DashboardPage(mess, this));
        register("members", new MembersPage(mess, this));
        register("meals", new MealsPage(mess, this));
        register("bazar", new BazarPage(mess, this));
        register("payments", new PaymentsPage(mess, this));
        register("calculator", new CalculatorPage(mess, this));
        register("inventory", new InventoryPage(mess, this));
        register("reports", new ReportsPage(mess, this));
        register("settings", new SettingsPage(mess, this));
        navigate("dashboard");
    }

    private void register(String key, Page p) { pages.put(key, p); container.add(p, key); }

    public Window window() { return SwingUtilities.getWindowAncestor(this); }
    public void toast(String msg, Toast.Kind kind) { Toast.show(this, msg, kind); }

    public void navigate(String key) {
        current = pages.get(key);
        current.refresh();
        container.showPage(key);
        buttons.forEach((k, b) -> b.setSelected(k.equals(key)));
        updateHeader();
    }

    /** Called by pages after they modify data. */
    public void dataChanged() {
        if (current != null) current.refresh();
        updateHeader();
    }

    private void updateHeader() {
        if (current != null) { title.setText(current.getTitle()); subtitle.setText(current.getSubtitle()); }
        brand.setText(mess.getSettings().getMessName());
        bell.setBadge(!mess.getNotifications().isEmpty());
    }

    // ------------------------------------------------------------------ sidebar
    private JComponent buildSidebar() {
        JPanel s = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Theme.EMERALD_DEEP, 0, getHeight(), new Color(0x043C2D)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setPreferredSize(new Dimension(252, 10));
        s.setBorder(new EmptyBorder(26, 16, 20, 16));

        JPanel brandRow = Ui.transparent(new BorderLayout(12, 0));
        brandRow.add(new LogoIcon(48, Color.WHITE, new Color(255, 255, 255, 30)), BorderLayout.WEST);
        JPanel t = Ui.transparent(new GridLayout(2, 1));
        t.add(Ui.label("EFWB", Theme.heading(21), Color.WHITE));
        t.add(Ui.label("Smart Mess Manager", Theme.body(11.5f), Theme.GOLD));
        brandRow.add(t, BorderLayout.CENTER);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        s.add(brandRow);
        s.add(Box.createVerticalStrut(30));
        JLabel menuLabel = Ui.label("  MAIN MENU", Theme.bold(10.5f), new Color(0x6FB59C));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.add(menuLabel);
        s.add(Box.createVerticalStrut(10));
        for (SidebarButton b : buttons.values()) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            s.add(b);
            s.add(Box.createVerticalStrut(4));
        }
        s.add(Box.createVerticalGlue());
        JPanel tag = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.aa(g2);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setColor(new Color(214, 168, 79, 90));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.dispose();
            }
        };
        tag.setOpaque(false);
        tag.setBorder(new EmptyBorder(14, 16, 14, 16));
        tag.add(Ui.label("<html><body style='width:170px'>Together We Eat,<br>Together We Manage.</body></html>", Theme.bold(12.5f), Theme.GOLD), BorderLayout.CENTER);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        tag.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        s.add(tag);
        return s;
    }

    // ------------------------------------------------------------------ header
    private JComponent buildHeader() {
        JPanel h = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        h.setBorder(new EmptyBorder(14, 30, 14, 24));
        JPanel left = Ui.transparent(new GridLayout(2, 1, 0, 2));
        left.add(title);
        left.add(subtitle);
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.add(new Chip(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.ENGLISH)), IconType.CALENDAR, false, Theme.BG));
        bell.addActionListener(e -> showNotifications());
        right.add(bell);
        right.add(brand);
        h.add(left, BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private void showNotifications() {
        JPopupMenu pop = new JPopupMenu();
        pop.setBorder(new LineBorder(Theme.BORDER));
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(14, 16, 10, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.gridy = 0;
        p.add(Ui.label("Notifications", Theme.heading(15), Theme.TEXT), c);
        List<Notification> list = mess.getNotifications();
        if (list.isEmpty()) {
            c.gridy++; c.insets = new Insets(14, 0, 8, 0);
            p.add(Widgets.emptyState(IconType.CHECK, "You're all caught up", "No alerts right now."), c);
        }
        for (Notification n : list) {
            c.gridy++; c.insets = new Insets(10, 0, 0, 0);
            Color dot = n.getLevel() == Notification.Level.DANGER ? Theme.RED : n.getLevel() == Notification.Level.WARNING ? Theme.GOLD : Theme.ACCENT;
            JPanel row = Ui.transparent(new BorderLayout(10, 0));
            JComponent d = new JComponent() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    Theme.aa(g2);
                    g2.setColor(dot);
                    g2.fillOval(0, 5, 10, 10);
                    g2.dispose();
                }
            };
            d.setPreferredSize(new Dimension(12, 20));
            row.add(d, BorderLayout.WEST);
            row.add(Ui.label("<html><body style='width:270px'>" + n.getText() + "</body></html>", Theme.body(12.5f), Theme.TEXT), BorderLayout.CENTER);
            p.add(row, c);
        }
        pop.add(p);
        pop.show(bell, bell.getWidth() - 340, bell.getHeight() + 8);
    }
}
