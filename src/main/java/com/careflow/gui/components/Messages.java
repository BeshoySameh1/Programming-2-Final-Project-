package com.careflow.gui.components;

import java.awt.Component;
import javax.swing.JOptionPane;

/** Same style of feedback messages in the whole application. */
public final class Messages {

    private Messages() { }

    public static void success(Component parent, String text) {
        JOptionPane.showMessageDialog(parent, text, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String text) {
        JOptionPane.showMessageDialog(parent, text, "Please check", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String text) {
        JOptionPane.showMessageDialog(parent, text, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Used before destructive actions (cancel, deactivate, reject ...). Returns true for "Yes". */
    public static boolean confirm(Component parent, String text) {
        int answer = JOptionPane.showConfirmDialog(parent, text, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }

    /** Shown by buttons that need a selected table row. */
    public static void selectRowFirst(Component parent) {
        info(parent, "Please select a row in the table first.");
    }
}
