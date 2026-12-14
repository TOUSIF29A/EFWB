package ui;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import exception.DataStorageException;
import service.MessService;
import ui.components.LogoIcon;

/** The application window: loads saved data, builds the layout and shows itself. */
public class MessManagementGUI extends JFrame {
    private final MessService messService;

    public MessManagementGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        Theme.installDefaults();

        messService = new MessService();
        try {
            messService.load();
        } catch (DataStorageException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "EFWB - data error", JOptionPane.WARNING_MESSAGE);
        }

        setTitle("Eat Food With Brotherhood (EFWB) - " + messService.getSettings().getMessName());
        setIconImage(LogoIcon.toImage(128));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new AppShell(messService));
        setSize(1380, 860);
        setMinimumSize(new Dimension(1160, 720));
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
