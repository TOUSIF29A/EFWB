package ui;

import java.awt.*;
import java.util.*;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;

/** Central design system: colours, fonts, money formatting. */
public final class Theme {
    private Theme() { }

    public static final Color EMERALD_DEEP = new Color(0x064E3B);
    public static final Color EMERALD = new Color(0x047857);
    public static final Color ACCENT = new Color(0x10B981);
    public static final Color BG = new Color(0xF5F7F4);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x172B24);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color GOLD = new Color(0xD6A84F);
    public static final Color BORDER = new Color(0xE5EAE6);
    public static final Color MINT = new Color(0xECFDF5);
    public static final Color MINT_DARK = new Color(0xD1FAE5);
    public static final Color ROW_HOVER = new Color(0xF8FBF9);
    public static final Color RED = new Color(0xDC2626);
    public static final Color RED_BG = new Color(0xFEF2F2);
    public static final Color AMBER = new Color(0xB45309);
    public static final Color AMBER_BG = new Color(0xFEF3C7);

    private static final Set<String> FAMILIES = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
    public static final String HEADING_FAMILY = pick("Poppins", "Montserrat", "Segoe UI", "SF Pro Display", "Helvetica Neue", "Arial");
    public static final String BODY_FAMILY = pick("Inter", "Segoe UI", "SF Pro Text", "Helvetica Neue", "Arial");

    private static String pick(String... names) {
        for (String n : names) if (FAMILIES.contains(n)) return n;
        return Font.SANS_SERIF;
    }

    public static Font heading(float size) { return new Font(HEADING_FAMILY, Font.BOLD, 12).deriveFont(size); }
    public static Font body(float size) { return new Font(BODY_FAMILY, Font.PLAIN, 12).deriveFont(size); }
    public static Font bold(float size) { return new Font(BODY_FAMILY, Font.BOLD, 12).deriveFont(size); }

    // ---------- money ----------
    private static String currency = fallbackCurrency("\u09F3");

    private static String fallbackCurrency(String c) {
        String s = (c == null || c.trim().isEmpty()) ? "\u09F3" : c.trim();
        if (s.equals("\u09F3") && !body(13).canDisplay('\u09F3')) s = "Tk";
        return s.matches(".*[A-Za-z]$") ? s + " " : s;
    }

    public static void setCurrency(String c) { currency = fallbackCurrency(c); }
    public static String getCurrency() { return currency; }

    public static String money(double v) {
        return (v < -0.004 ? "-" : "") + currency + String.format(Locale.US, "%,.2f", Math.abs(v));
    }

    public static String moneyShort(double v) {
        return (v < -0.5 ? "-" : "") + currency + String.format(Locale.US, "%,.0f", Math.abs(v));
    }

    public static String num(double v) {
        return v == Math.floor(v) ? String.format(Locale.US, "%,d", (long) v) : String.format(Locale.US, "%,.2f", v);
    }

    public static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static void installDefaults() {
        Font f = body(13);
        for (Object key : Collections.list(UIManager.getDefaults().keys()))
            if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key, new FontUIResource(f));
        UIManager.put("ScrollBarUI", "ui.components.ModernScrollBarUI");
        UIManager.put("ToolTip.background", new Color(0x0F2A22));
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new EmptyBorder(6, 10, 6, 10));
        UIManager.put("Panel.background", BG);
    }
}
