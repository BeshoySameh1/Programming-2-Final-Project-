package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

/** One menu entry of the left sidebar (icon + text). The selected one is highlighted. */
public class SidebarItem extends JPanel {

    private final String icon;
    private final String text;
    private boolean selected;
    private boolean hover;

    public SidebarItem(String icon, String text, Runnable onClick) {
        this.icon = icon;
        this.text = text;
        setOpaque(false);
        setPreferredSize(new Dimension(200, 42));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(text);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public String getText() {
        return text;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (selected) {
            g2.setColor(Theme.SIDEBAR_SEL);
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 10, 10);
            g2.setColor(Theme.TEAL);
            g2.fillRoundRect(0, 2, 4, getHeight() - 4, 4, 4);
        } else if (hover) {
            g2.setColor(new Color(0x17375A));
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 10, 10);
        }

        Color textColor = selected ? Color.WHITE : Theme.SIDEBAR_TEXT;
        g2.setColor(textColor);
        g2.setFont(Theme.font(selected ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 13));
        FontMetrics fm = g2.getFontMetrics();
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(text, 44, y);
        // the icon uses the logical "SansSerif" font because it can show symbols on every OS
        g2.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 15));
        g2.drawString(icon, 16, y + 1);
        g2.dispose();
    }
}
