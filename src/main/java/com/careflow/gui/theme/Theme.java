package com.careflow.gui.theme;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;

/** All colors and fonts of the application are kept here, so every screen looks the same. */
public final class Theme {

    private Theme() { }

    // ---- colors ----
    public static final Color SIDEBAR      = new Color(0x0F2A44);
    public static final Color SIDEBAR_SEL  = new Color(0x1F4E79);
    public static final Color SIDEBAR_TEXT = new Color(0xC9D6E3);
    public static final Color TEAL         = new Color(0x17A398);
    public static final Color BLUE         = new Color(0x2B78C5);
    public static final Color ORANGE       = new Color(0xF0A040);
    public static final Color PURPLE       = new Color(0x7E62C9);
    public static final Color GREEN        = new Color(0x22A06B);
    public static final Color RED          = new Color(0xE05A5A);
    public static final Color LIGHT_BLUE   = new Color(0x63B4D6);

    public static final Color BACKGROUND   = new Color(0xF3F6FA);
    public static final Color CARD         = Color.WHITE;
    public static final Color BORDER       = new Color(0xE1E7EF);
    public static final Color FIELD        = new Color(0xF4F7FB);
    public static final Color ROW_ALT      = new Color(0xF7F9FC);
    public static final Color TITLE        = new Color(0x16325C);
    public static final Color TEXT         = new Color(0x2B3A4A);
    public static final Color MUTED        = new Color(0x7A8AA0);

    // ---- fonts ----
    private static final String FAMILY = pickFamily();

    public static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    public static final Font PAGE_TITLE = font(Font.BOLD, 24);
    public static final Font CARD_TITLE = font(Font.BOLD, 16);
    public static final Font BIG_NUMBER = font(Font.BOLD, 28);
    public static final Font NORMAL     = font(Font.PLAIN, 13);
    public static final Font BOLD       = font(Font.BOLD, 13);
    public static final Font SMALL      = font(Font.PLAIN, 11);
    public static final Font SMALL_BOLD = font(Font.BOLD, 11);

    /** Uses the first font that exists on this computer (Windows / macOS / Linux). */
    private static String pickFamily() {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : new String[] {"Segoe UI", "Helvetica Neue", "Verdana", "Arial"}) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;
    }
}
