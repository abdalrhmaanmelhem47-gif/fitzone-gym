package com.fitzone.ui;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

/** Colours and fonts shared by every screen (uses the built-in Nimbus look and feel). */
public final class UiTheme {

    public static final Color PRIMARY = new Color(0xE8, 0x5D, 0x04);
    public static final Color DARK = new Color(0x1F, 0x29, 0x37);
    public static final Color SUCCESS = new Color(0x15, 0x80, 0x3D);
    public static final Color ERROR = new Color(0xB9, 0x1C, 0x1C);
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);

    private UiTheme() {
    }

    public static void install() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // fall back to the default look and feel
        }
        UIManager.put("nimbusOrange", PRIMARY);
        UIManager.put("nimbusBase", DARK);
        UIManager.put("control", new Color(0xF8, 0xFA, 0xFC));
    }
}
