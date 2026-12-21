package com.careflow;

import com.careflow.gui.LoginFrame;
import com.careflow.data.FileManager;
import com.careflow.data.HospitalData;
import com.careflow.data.HospitalDataLoader;
import com.careflow.facade.HospitalManagementFacade;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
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
        FileManager<HospitalData> store = new FileManager<>(Paths.get("data", "com.careflow.dat"), HospitalData.class);
        HospitalDataLoader.Result loaded = HospitalDataLoader.loadOrCreate(store);
        HospitalManagementFacade facade = new HospitalManagementFacade(store, loaded.getData());
        SwingUtilities.invokeLater(() -> {
            if (loaded.hasWarning()) {
                JOptionPane.showMessageDialog(null, loaded.getWarning(), "Data warning", JOptionPane.WARNING_MESSAGE);
            }
            new LoginFrame(facade).setVisible(true);
        });
    }
}
