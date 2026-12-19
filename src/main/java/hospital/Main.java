package hospital;

import hospital.gui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Starts the application. */
public class Main {

    public static void main(String[] args) {
        // smoother text on all systems
        System.setProperty("awt.useSystemAAFontSettings", "on");
        try {
            // the same Java look on Windows and macOS, our Theme colors do the rest
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Could not set the look and feel: " + e.getMessage());
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
