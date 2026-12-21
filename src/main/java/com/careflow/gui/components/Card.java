package com.careflow.gui.components;

import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** White rounded card with a title, an optional subtitle and an optional action on the right. */
public class Card extends RoundedPanel {

    private final JPanel body = new JPanel(new BorderLayout());

    public Card() {
        super(new BorderLayout(0, 14), 18, Theme.CARD, Theme.BORDER);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        body.setOpaque(false);
        add(body, BorderLayout.CENTER);
    }

    public Card(String title, String subtitle, JComponent action) {
        this();
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(UI.label(title, Theme.CARD_TITLE, Theme.TITLE));
        if (subtitle != null) {
            texts.add(Box.createVerticalStrut(4));
            JLabel sub = UI.label(subtitle, Theme.SMALL, Theme.MUTED);
            texts.add(sub);
        }
        head.add(texts, BorderLayout.WEST);
        if (action != null) {
            JPanel right = new JPanel();
            right.setOpaque(false);
            right.add(action);
            head.add(right, BorderLayout.EAST);
        }
        add(head, BorderLayout.NORTH);
    }

    /** The area under the title where the screen puts its content. */
    public JPanel body() {
        return body;
    }
}
