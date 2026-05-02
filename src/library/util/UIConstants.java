package library.util;

import java.awt.*;

/**
 * Central design tokens for the entire UI.
 * Change values here to restyle the whole application.
 */
public class UIConstants {

    // ── Colour Palette ────────────────────────────────
    public static final Color BG_DARK       = new Color(15,  17,  26);   // main background
    public static final Color BG_PANEL      = new Color(22,  25,  37);   // sidebar / panels
    public static final Color BG_CARD       = new Color(28,  32,  46);   // card background
    public static final Color BG_INPUT      = new Color(35,  40,  56);   // form fields
    public static final Color BG_TABLE_ALT  = new Color(25,  29,  42);   // alternating table rows

    public static final Color ACCENT        = new Color(99,  102, 241);  // indigo
    public static final Color ACCENT_SOFT   = new Color(99,  102, 241, 30);
    public static final Color ACCENT_HOVER  = new Color(79,  82,  221);

    public static final Color SUCCESS       = new Color(16,  185, 129);  // green
    public static final Color WARNING       = new Color(245, 158,  11);  // amber
    public static final Color DANGER        = new Color(239,  68,  68);  // red
    public static final Color INFO          = new Color(59,  130, 246);  // blue

    public static final Color TEXT_PRIMARY  = new Color(240, 240, 237);
    public static final Color TEXT_SECONDARY= new Color(148, 163, 184);
    public static final Color TEXT_MUTED    = new Color(71,   85, 105);
    public static final Color BORDER        = new Color(45,   50,  70);

    // ── Fonts ─────────────────────────────────────────
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FONT_HEADING   = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO      = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font FONT_NAV       = new Font("Segoe UI", Font.PLAIN, 13);

    // ── Sizes ─────────────────────────────────────────
    public static final int  SIDEBAR_W      = 210;
    public static final int  TOPBAR_H       = 60;
    public static final int  CARD_RADIUS    = 12;
    public static final int  BTN_RADIUS     = 8;

    // ── Table row height ──────────────────────────────
    public static final int  ROW_HEIGHT     = 32;

    private UIConstants() {} // utility class
}
