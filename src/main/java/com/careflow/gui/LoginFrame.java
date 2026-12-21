package com.careflow.gui;

import com.careflow.gui.components.AppButton;
import com.careflow.gui.components.UI;
import com.careflow.gui.theme.Theme;
import com.careflow.facade.HospitalFacade;
import com.careflow.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** First window: username, password and sign in. */
public class LoginFrame extends JFrame {

    private final JTextField username = UI.field("Enter your username");
    private final JPasswordField password = UI.passwordField();
    private final JLabel error = UI.label(" ", Theme.SMALL_BOLD, Theme.RED);
    private final HospitalFacade facade;

    public LoginFrame(HospitalFacade facade) {
        super("CareFlow - Sign in");
        this.facade = facade;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 600);
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(brandPanel(), BorderLayout.WEST);
        add(formPanel(), BorderLayout.CENTER);
    }

    /** Navy left side with the logo and a short text. */
    private JPanel brandPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.SIDEBAR);
        p.setPreferredSize(new Dimension(380, 600));
        p.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        p.add(UI.logo(), BorderLayout.NORTH);
        p.add(UI.vertical(
                UI.label("Smart Hospital", Theme.font(java.awt.Font.BOLD, 28), Color.WHITE),
                UI.label("Management System", Theme.font(java.awt.Font.BOLD, 28), Color.WHITE),
                UI.gap(14),
                UI.label("Patients, appointments, queue, consultations,", Theme.NORMAL, Theme.SIDEBAR_TEXT),
                UI.label("pharmacy and billing in one place.", Theme.NORMAL, Theme.SIDEBAR_TEXT)),
                BorderLayout.SOUTH);
        return p;
    }

    /** White right side with the sign-in form in the middle. */
    private JPanel formPanel() {
        JPanel outer = new JPanel(new GridBagLayout());   // GridBagLayout centers its child
        outer.setBackground(Color.WHITE);

        AppButton signIn = new AppButton("Sign In", Theme.BLUE);
        signIn.addActionListener(e -> signIn());
        getRootPane().setDefaultButton(signIn);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JPanel form = UI.vertical(
                UI.label("Welcome back", Theme.PAGE_TITLE, Theme.TITLE),
                UI.gap(6),
                UI.label("Sign in to continue to CareFlow", Theme.NORMAL, Theme.MUTED),
                UI.gap(28),
                UI.formField("Username", username),
                UI.gap(14),
                UI.formField("Password", password),
                UI.gap(14),
                UI.label("Demo: admin / admin123", Theme.SMALL, Theme.MUTED),
                UI.gap(10),
                error,
                UI.gap(10),
                signIn);
        form.setPreferredSize(new Dimension(340, 420));
        outer.add(form);
        return outer;
    }

    private void signIn() {
        String name = username.getText().trim();
        if (name.isEmpty() || password.getPassword().length == 0) {
            error.setText("Please enter your username and password.");
            return;
        }
        // TODO: check the username and password with HospitalFacade.login(...)
        User user = facade.login(name, new String(password.getPassword()));
        if (user == null) {
            error.setText("Username or password is incorrect.");
            return;
        }
        MainFrame main = new MainFrame(facade, user);
        main.setVisible(true);
        dispose();
    }
}
