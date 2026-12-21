package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Dashboard card: colored icon + title, a big number and a small note under it. */
public class StatCard extends RoundedPanel {

    private final JLabel value;
    private final JLabel note;

    /**
     * @param showIcon   true = colored square next to the title (dashboard style),
     *                   false = the number itself is colored (queue style)
     */
    public StatCard(String title, String startValue, String startNote, Color color, boolean showIcon) {
        super(new BorderLayout(0, 8), 18, Theme.CARD, Theme.BORDER);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        head.setOpaque(false);
        if (showIcon) {
            head.add(UI.colorSquare(color, 26));
            head.add(javax.swing.Box.createHorizontalStrut(10));
        }
        head.add(UI.label(title, Theme.BOLD, Theme.TEXT));
        add(head, BorderLayout.NORTH);

        value = UI.label(startValue, Theme.BIG_NUMBER, showIcon ? Theme.TITLE : color);
        add(value, BorderLayout.CENTER);

        note = UI.label(startNote == null ? " " : startNote, Theme.SMALL, Theme.MUTED);
        add(note, BorderLayout.SOUTH);
    }

    public void setValue(String text) {
        value.setText(text);
    }

    public void setNote(String text) {
        note.setText(text);
    }
}
