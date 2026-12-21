package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Flat rounded button. "filled" buttons use a strong color, the others are light gray. */
public class AppButton extends JButton {

    private Color base;
    private boolean filled;
    private boolean hover;

    public AppButton(String text, Color color) {
        this(text, color, true);
    }

    public AppButton(String text, Color color, boolean filled) {
        super(text);
        this.base = color;
        this.filled = filled;
        setFont(Theme.BOLD);
        setForeground(filled ? Color.WHITE : Theme.TITLE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    /** Used by toggle groups (Day / Week / Month, Vitals / Diagnosis ...). */
    public void setSelectedStyle(boolean selected) {
        filled = selected;
        setForeground(selected ? Color.WHITE : Theme.TITLE);
        repaint();
    }

    public void setColor(Color color) {
        base = color;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = filled ? base : new Color(0xE9EEF5);
        if (hover && isEnabled()) {
            c = filled ? base.darker() : new Color(0xDDE4EE);
        }
        if (!isEnabled()) {
            c = new Color(0xD5DCE5);
        }
        g2.setColor(c);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}
