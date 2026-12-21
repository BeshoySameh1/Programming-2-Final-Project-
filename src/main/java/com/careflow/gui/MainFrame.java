package com.careflow.gui;

import com.careflow.gui.components.Messages;
import com.careflow.gui.components.RoundedPanel;
import com.careflow.gui.components.SidebarItem;
import com.careflow.gui.components.ThinScrollBarUI;
import com.careflow.gui.components.UI;
import com.careflow.gui.screens.AppointmentsScreen;
import com.careflow.gui.screens.BillingScreen;
import com.careflow.gui.screens.ConsultationScreen;
import com.careflow.gui.screens.DashboardScreen;
import com.careflow.gui.screens.DoctorsScreen;
import com.careflow.gui.screens.PatientsScreen;
import com.careflow.gui.screens.PharmacyScreen;
import com.careflow.gui.screens.QueueScreen;
import com.careflow.gui.screens.ReportsScreen;
import com.careflow.gui.screens.Screen;
import com.careflow.gui.screens.UsersScreen;
import com.careflow.gui.theme.Theme;
import com.careflow.facade.HospitalFacade;
import com.careflow.model.User;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Main window: sidebar menu on the left, header on top, the selected screen in the middle. */
public class MainFrame extends JFrame {
    private final HospitalFacade facade;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Screen> screens = new LinkedHashMap<>();
    private final List<SidebarItem> menuItems = new ArrayList<>();

    private final JLabel title = UI.label("", Theme.PAGE_TITLE, Theme.TITLE);
    private final JLabel subtitle = UI.label("", Theme.SMALL, Theme.MUTED);

    public MainFrame(HospitalFacade facade, User user) {
        super("CareFlow - Smart Hospital Management System");
        this.facade = facade;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 840);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        // create only the screens this role is allowed to open
        for (String name : user.getScreens()) {
            Screen screen = createScreen(name);
            screens.put(name, screen);
            content.add(wrapInScroll(screen), name);
        }

        JPanel right = new JPanel(new BorderLayout());
        right.add(header(), BorderLayout.NORTH);
        right.add(content, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(sidebar(user.getName(), user.getRole().getDisplayName()), BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        open("Overview");
    }

    private static Screen createScreen(String name) {
        switch (name) {
            case "Patients":         return new PatientsScreen();
            case "Appointments":     return new AppointmentsScreen();
            case "Patient Queue":    return new QueueScreen();
            case "Consultations":    return new ConsultationScreen();
            case "Pharmacy":         return new PharmacyScreen();
            case "Billing":          return new BillingScreen();
            case "Reports":          return new ReportsScreen();
            case "Doctors":          return new DoctorsScreen();
            case "Users & Settings": return new UsersScreen();
            default:                 return new DashboardScreen();
        }
    }

    private static String iconFor(String name) {
        switch (name) {
            case "Overview":      return "⌂";
            case "Patients":      return "☺";
            case "Appointments":  return "▦";
            case "Patient Queue": return "≡";
            case "Consultations": return "✚";
            case "Pharmacy":      return "▣";
            case "Billing":       return "$";
            case "Reports":       return "▤";
            case "Doctors":       return "⚕";
            default:              return "⚙";
        }
    }

    /** Shows a screen and highlights its menu item. */
    private void open(String name) {
        Screen screen = screens.get(name);
        title.setText(screen.getTitle());
        subtitle.setText(screen.getSubtitle());
        for (SidebarItem item : menuItems) {
            item.setSelected(item.getText().equals(name));
        }
        screen.refresh();
        cards.show(content, name);
    }

    private JScrollPane wrapInScroll(Screen screen) {
        JScrollPane sp = new JScrollPane(screen);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // ---------- sidebar ----------

    private JPanel sidebar(String userName, String role) {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(240, 100));
        side.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));

        side.add(UI.logo(), BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.add(Box.createVerticalStrut(30));
        for (String name : screens.keySet()) {
            SidebarItem item = new SidebarItem(iconFor(name), name, () -> open(name));
            menuItems.add(item);
            menu.add(item);
            menu.add(Box.createVerticalStrut(4));
        }
        side.add(menu, BorderLayout.CENTER);
        side.add(userChip(userName, role), BorderLayout.SOUTH);
        return side;
    }

    /** Box at the bottom of the sidebar with the user name; clicking it logs out. */
    private JPanel userChip(String userName, String role) {
        RoundedPanel chip = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 8), 12, new Color(0x173A5E), null);
        chip.add(UI.dot(Theme.LIGHT_BLUE, 30));
        chip.add(UI.vertical(
                UI.label(userName, Theme.BOLD, Color.WHITE),
                UI.label(role + " • Log out", Theme.SMALL, Theme.SIDEBAR_TEXT)));
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.setToolTipText("Click to log out");
        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (Messages.confirm(MainFrame.this, "Do you want to log out?")) {
                    dispose();
                    facade.logout();
                    new LoginFrame(facade).setVisible(true);
                }
            }
        });
        return chip;
    }

    // ---------- header ----------

    private JPanel header() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Color.WHITE);
        h.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 26, 12, 26)));
        h.add(UI.vertical(title, UI.gap(2), subtitle), BorderLayout.WEST);

        // "Online" pill on the right
        RoundedPanel online = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 6, 6), 16, new Color(0xEAF2FA), null);
        online.add(UI.dot(Theme.GREEN, 8));
        online.add(UI.label("Online", Theme.SMALL_BOLD, Theme.GREEN));
        JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pillHolder.setOpaque(false);
        pillHolder.add(online);
        h.add(pillHolder, BorderLayout.EAST);
        return h;
    }
}
