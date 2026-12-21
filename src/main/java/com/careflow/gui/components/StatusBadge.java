package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Rounded colored label for a status (status indicator).
 * The color is chosen from the text, so all screens use the same colors.
 */
public class StatusBadge extends JComponent {

    private final String text;
    private final Color background;

    public StatusBadge(String text, Color background) {
        this.text = text;
        this.background = background;
        setFont(Theme.SMALL_BOLD);
        setPreferredSize(new Dimension(110, 26));
    }

    /** Green = good / done, orange = waiting / warning, red = problem, blue = normal. */
    public static Color colorFor(String status) {
        String s = status.toUpperCase().replace(' ', '_');
        switch (s) {
            case "COMPLETED": case "PAID": case "IN_STOCK": case "ACTIVE":
            case "DISPENSED": case "AVAILABLE":
                return Theme.GREEN;
            case "WAITING": case "LOW_STOCK": case "PARTIALLY_PAID": case "PENDING":
            case "CHECKED_IN": case "PARTIAL":
                return Theme.ORANGE;
            case "CANCELLED": case "NO_SHOW": case "OUT_OF_STOCK": case "UNPAID":
            case "INACTIVE": case "REJECTED": case "URGENT": case "EMERGENCY":
                return Theme.RED;
            case "IN_PROGRESS": case "CALLED": case "IN_CONSULTATION":
                return Theme.PURPLE;
            default:
                return Theme.BLUE;   // BOOKED, Upcoming, Normal ...
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(background);
        g2.fillRect(0, 0, getWidth(), getHeight());

        Color c = colorFor(text);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 20;
        int h = 22;
        int x = 12;
        int y = (getHeight() - h) / 2;
        // light version of the color behind, strong color for the text
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 35));
        g2.fillRoundRect(x, y, w, h, h, h);
        g2.setColor(c.darker());
        g2.drawString(text, x + 10, y + (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
