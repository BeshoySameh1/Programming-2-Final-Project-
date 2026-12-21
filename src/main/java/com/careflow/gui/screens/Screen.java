package com.careflow.gui.screens;

import com.careflow.gui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;

/**
 * Parent class of every screen in the main window.
 * Each screen gives a title and a subtitle that the header shows.
 */
public abstract class Screen extends JPanel implements Scrollable {

    private final String title;
    private final String subtitle;

    protected Screen(String title, String subtitle) {
        super(new BorderLayout(0, 18));
        this.title = title;
        this.subtitle = subtitle;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    /** Called every time the user opens the screen, to reload its data. */
    public void refresh() {
        // no data yet; later each screen asks the facade for fresh data here
    }

    // ---- Scrollable: the screen fills the window width, and scrolls only when the window is too short ----

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        Container parent = getParent();
        return parent instanceof JViewport && parent.getHeight() > getPreferredSize().height;
    }
}
