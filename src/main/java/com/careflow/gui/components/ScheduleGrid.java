package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

/**
 * Doctor schedule view: times on the left (8:00 - 15:00), one column per doctor,
 * and a colored block for every booked appointment.
 */
public class ScheduleGrid extends JComponent {

    public static final int FIRST_HOUR = 8;
    public static final int LAST_HOUR = 15;
    private static final int TIME_WIDTH = 60;
    private static final int HEADER = 34;
    private static final int HOUR_HEIGHT = 56;

    /** One appointment block shown in the grid. */
    public static class Block {
        int doctorIndex;
        double startHour;     // 9.5 means 9:30
        String patient;
        String status;

        public Block(int doctorIndex, double startHour, String patient, String status) {
            this.doctorIndex = doctorIndex;
            this.startHour = startHour;
            this.patient = patient;
            this.status = status;
        }
    }

    private List<String> doctors = new ArrayList<>();
    private List<Block> blocks = new ArrayList<>();

    public ScheduleGrid() {
        setPreferredSize(new Dimension(700, HEADER + (LAST_HOUR - FIRST_HOUR) * HOUR_HEIGHT + 20));
    }

    public void setData(List<String> doctors, List<Block> blocks) {
        this.doctors = doctors;
        this.blocks = blocks;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // hour lines and labels
        g2.setFont(Theme.SMALL);
        for (int h = FIRST_HOUR; h <= LAST_HOUR; h++) {
            int y = HEADER + (h - FIRST_HOUR) * HOUR_HEIGHT;
            g2.setColor(Theme.MUTED);
            g2.drawString(h + ":00", 8, y + 4);
            g2.setColor(Theme.BORDER);
            g2.drawLine(TIME_WIDTH, y, getWidth() - 10, y);
        }

        if (doctors.isEmpty()) {
            g2.setFont(Theme.NORMAL);
            g2.setColor(Theme.MUTED);
            String msg = "No doctors or appointments yet. Add doctors first, then book appointments.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, TIME_WIDTH + (getWidth() - TIME_WIDTH - fm.stringWidth(msg)) / 2, HEADER + 3 * HOUR_HEIGHT);
            g2.dispose();
            return;
        }

        // doctor names on top
        int colWidth = (getWidth() - TIME_WIDTH - 10) / doctors.size();
        g2.setFont(Theme.SMALL_BOLD);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < doctors.size(); i++) {
            String name = doctors.get(i);
            int x = TIME_WIDTH + i * colWidth + (colWidth - fm.stringWidth(name)) / 2;
            g2.setColor(Theme.TITLE);
            g2.drawString(name, x, 20);
        }

        // appointment blocks (30 minutes each)
        for (Block b : blocks) {
            int x = TIME_WIDTH + b.doctorIndex * colWidth + 8;
            int y = HEADER + (int) ((b.startHour - FIRST_HOUR) * HOUR_HEIGHT) + 3;
            Color c = StatusBadge.colorFor(b.status);
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 40));
            g2.fillRoundRect(x, y, colWidth - 16, HOUR_HEIGHT / 2 + 6, 8, 8);
            g2.setColor(Theme.TITLE);
            g2.setFont(Theme.SMALL_BOLD);
            g2.drawString(b.patient, x + 8, y + 15);
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.SMALL);
            g2.drawString(b.status, x + 8, y + 29);
        }
        g2.dispose();
    }
}
