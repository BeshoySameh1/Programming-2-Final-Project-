package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Weekly bar chart of the dashboard.
 * Each day has a dark bar (visits) with a light bar inside it (completed consultations).
 */
public class BarChart extends JComponent {

    private final String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private int[] visits = new int[7];
    private int[] completed = new int[7];

    public BarChart() {
        setPreferredSize(new Dimension(500, 230));
    }

    /** Called later when real data exists. */
    public void setData(int[] visits, int[] completed) {
        this.visits = visits;
        this.completed = completed;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int left = 10;
        int bottom = getHeight() - 26;
        int chartHeight = bottom - 10;
        int chartWidth = getWidth() - 2 * left;

        // horizontal guide lines
        g2.setColor(Theme.BORDER);
        for (int i = 0; i <= 4; i++) {
            int y = bottom - i * chartHeight / 4;
            g2.drawLine(left, y, left + chartWidth, y);
        }

        int max = 0;
        for (int v : visits) {
            max = Math.max(max, v);
        }
        boolean empty = (max == 0);
        if (empty) {
            max = 1;   // avoid dividing by zero
        }

        g2.setFont(Theme.SMALL);
        FontMetrics fm = g2.getFontMetrics();
        int slot = chartWidth / days.length;
        int barWidth = Math.min(42, slot / 2);
        for (int i = 0; i < days.length; i++) {
            int x = left + i * slot + (slot - barWidth) / 2;
            int h1 = visits[i] * (chartHeight - 10) / max;
            int h2 = completed[i] * (chartHeight - 10) / max;
            g2.setColor(Theme.BLUE);
            g2.fillRoundRect(x, bottom - h1, barWidth, h1, 8, 8);
            g2.setColor(Theme.LIGHT_BLUE);
            g2.fillRoundRect(x, bottom - h2, barWidth, h2, 8, 8);

            g2.setColor(Theme.MUTED);
            g2.drawString(days[i], x + (barWidth - fm.stringWidth(days[i])) / 2, bottom + 18);
        }

        if (empty) {
            String msg = "No appointments this week yet";
            g2.setFont(Theme.NORMAL);
            fm = g2.getFontMetrics();
            g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, bottom / 2);
        }
        g2.dispose();
    }
}
