package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;

/** Small helper methods so the screens do not repeat the same styling code. */
public final class UI {

    private UI() { }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    /** Text field with a gray hint text shown while it is empty. */
    public static JTextField field(String hint) {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner() && hint != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Theme.MUTED);
                    g2.setFont(getFont());
                    int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                    g2.drawString(hint, getInsets().left, y);
                    g2.dispose();
                }
            }
        };
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    private static void styleField(JTextField f) {
        f.setFont(Theme.NORMAL);
        f.setForeground(Theme.TEXT);
        f.setBackground(Theme.FIELD);
        f.setBorder(fieldBorder());
        f.setPreferredSize(new Dimension(220, 38));
    }

    public static JTextArea area(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setFont(Theme.NORMAL);
        a.setForeground(Theme.TEXT);
        a.setBackground(Theme.FIELD);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return a;
    }

    public static JScrollPane areaScroll(JTextArea a) {
        JScrollPane sp = new JScrollPane(a);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        return sp;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(Theme.NORMAL);
        c.setForeground(Theme.TEXT);
        c.setBackground(Theme.FIELD);
        c.setPreferredSize(new Dimension(220, 38));
        c.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        // flat look: replace the old 3D arrow button with a simple "v" arrow
        c.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton("\u25BE");   // small down triangle
                b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
                b.setForeground(Theme.MUTED);
                b.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
                b.setContentAreaFilled(false);
                b.setFocusPainted(false);
                return b;
            }
        });
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return l;
            }
        });
        return c;
    }

    /** A label on top of an input, used in all forms. */
    public static JPanel formField(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(label(label, Theme.SMALL_BOLD, Theme.TEXT), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    /** Grid of form fields, "cols" fields per row. */
    public static JPanel formGrid(int cols, JComponent... fields) {
        JPanel p = new JPanel(new GridLayout(0, cols, 16, 14));
        p.setOpaque(false);
        for (JComponent f : fields) {
            p.add(f);
        }
        return p;
    }

    public static JPanel row(int gap, Component... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        for (Component c : items) {
            p.add(c);
        }
        return p;
    }

    public static JPanel rightRow(int gap, Component... items) {
        JPanel p = row(gap, items);
        ((FlowLayout) p.getLayout()).setAlignment(FlowLayout.RIGHT);
        return p;
    }

    public static JPanel vertical(Component... items) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (Component c : items) {
            if (c instanceof JComponent) {
                JComponent jc = (JComponent) c;
                jc.setAlignmentX(Component.LEFT_ALIGNMENT);
                // BoxLayout would make fields very tall, so keep their normal height
                if (!(jc instanceof JScrollPane) && !(jc instanceof JLabel)) {
                    jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, jc.getPreferredSize().height));
                }
            }
            p.add(c);
        }
        return p;
    }

    public static Component gap(int h) {
        return Box.createVerticalStrut(h);
    }

    /** Light gray centered text for screens or lists that have no data yet. */
    public static JLabel emptyText(String text) {
        JLabel l = label(text, Theme.NORMAL, Theme.MUTED);
        l.setHorizontalAlignment(JLabel.CENTER);
        return l;
    }

    /**
     * A group of buttons where only one is selected (like Day / Week / Month).
     * The listener (can be null) is called with the clicked button.
     */
    public static JPanel toggleGroup(String[] names, String selected, Color color, ActionListener listener) {
        JPanel p = row(8);
        List<AppButton> buttons = new ArrayList<>();
        for (String name : names) {
            AppButton b = new AppButton(name, color, name.equals(selected));
            b.setFont(Theme.SMALL_BOLD);
            b.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
            buttons.add(b);
            p.add(b);
        }
        for (AppButton b : buttons) {
            b.addActionListener(e -> {
                for (AppButton other : buttons) {
                    other.setSelectedStyle(other == b);
                }
                if (listener != null) {
                    listener.actionPerformed(e);
                }
            });
        }
        return p;
    }

    /** Small colored rounded square, used as the icon of the dashboard cards. */
    public static JComponent colorSquare(Color color, int size) {
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, size, size, 10, 10);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        c.setMaximumSize(new Dimension(size, size));
        return c;
    }

    /** Small colored dot (used in Recent Activity and the "Online" pill). */
    public static JComponent dot(Color color, int size) {
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, (getHeight() - size) / 2, size, size);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        return c;
    }

    /** The CareFlow logo: teal square with a white plus, then the name. */
    public static JPanel logo() {
        JComponent plus = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.TEAL);
                g2.fillRoundRect(0, 0, 36, 36, 10, 10);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(15, 8, 6, 20, 3, 3);
                g2.fillRoundRect(8, 15, 20, 6, 3, 3);
                g2.dispose();
            }
        };
        plus.setPreferredSize(new Dimension(36, 36));

        JPanel names = vertical(
                label("CareFlow", font(Font.BOLD, 20), Color.WHITE),
                label("HOSPITAL SYSTEM", font(Font.BOLD, 9), Theme.SIDEBAR_TEXT));
        JPanel p = row(10, plus, names);
        return p;
    }

    private static Font font(int style, int size) {
        return Theme.font(style, size);
    }
}
