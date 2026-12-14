package main;

import javax.swing.SwingUtilities;
import ui.MessManagementGUI;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            new MessManagementGUI();
        });
    }
}
