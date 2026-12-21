package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Table used in every screen: clean header, striped rows, colored status badges
 * and a gray message in the middle when the table has no rows.
 */
public class StyledTable extends JTable {

    private final String emptyMessage;
    private int statusColumn = -1;

    public StyledTable(String[] columns, String emptyMessage) {
        super(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // tables are read-only, editing is done with dialogs
            }
        });
        this.emptyMessage = emptyMessage;

        setFont(Theme.NORMAL);
        setForeground(Theme.TEXT);
        setRowHeight(38);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(Theme.BORDER);
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionBackground(new Color(0xE3EEFA));
        setSelectionForeground(Theme.TEXT);
        setFillsViewportHeight(true);
        setAutoCreateRowSorter(true);   // click a header to sort

        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(10, 36));
        header.setDefaultRenderer(new HeaderRenderer());

        setDefaultRenderer(Object.class, new CellRenderer());
    }

    /** The column with this name is drawn as a colored badge (In Stock, Waiting, PAID ...). */
    public void setStatusColumn(String name) {
        statusColumn = getColumnModel().getColumnIndex(name);
    }

    public DefaultTableModel model() {
        return (DefaultTableModel) getModel();
    }

    /** Puts the table inside a scroll pane without the default gray borders. */
    public JScrollPane inScroll() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ThinScrollBarUI());
        return sp;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0 && emptyMessage != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Theme.NORMAL);
            g2.setColor(Theme.MUTED);
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(emptyMessage)) / 2;
            int y = Math.min(getHeight() / 2, 60);
            g2.drawString(emptyMessage, x, y);
            g2.dispose();
        }
    }

    /** Small gray bold header text. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, col);
            l.setFont(Theme.SMALL_BOLD);
            l.setForeground(Theme.MUTED);
            l.setBackground(Color.WHITE);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return l;
        }
    }

    /** Normal cells: padding and striped rows. Status cells: a colored badge. */
    private class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            if (col == statusColumn && value != null) {
                return new StatusBadge(value.toString(), sel ? getSelectionBackground() : Color.WHITE);
            }
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, sel, false, row, col);
            l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            if (!sel) {
                l.setBackground(row % 2 == 0 ? Color.WHITE : Theme.ROW_ALT);
            }
            return l;
        }
    }
}
