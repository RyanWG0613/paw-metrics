import java.awt.Color;
import java.awt.Font;

/**
 * Centralized theme constants for PawMetrics UI.
 * Keep this simple: colors + fonts only, no heavy framework.
 */
public final class Theme {

    private Theme() {}

    // ----- Colors -----
    // Dark, premium top chrome
    public static final Color NAV_BG = Color.decode("#0B1220");
    public static final Color NAV_BG_ACCENT = Color.decode("#111C33");

    // Text
    public static final Color TEXT_PRIMARY = new Color(235, 238, 245);
    public static final Color TEXT_MUTED = new Color(170, 178, 192);

    // Buttons
    public static final Color BTN_BG = new Color(255, 255, 255, 22);
    public static final Color BTN_BG_HOVER = new Color(255, 255, 255, 34);
    public static final Color BTN_BG_SELECTED = Color.decode("#2B67F6");

    public static final Color BTN_TEXT = TEXT_PRIMARY;
    public static final Color BTN_TEXT_MUTED = new Color(220, 224, 233);

    // Content / dashboard surfaces
    public static final Color SURFACE_BG = new Color(245, 247, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT_DARK = new Color(45, 50, 65);
    public static final Color TEXT_SUBTLE = new Color(110, 115, 130);
    public static final Color ACCENT = Color.decode("#2B67F6");

    // Performance chart (light, matches dashboard cards)
    public static final Color CHART_PLOT_TOP = new Color(252, 253, 255);
    public static final Color CHART_PLOT_BOTTOM = new Color(245, 247, 252);
    public static final Color CHART_BORDER = new Color(225, 228, 235);
    public static final Color CHART_GRID = new Color(232, 236, 244);
    public static final Color CHART_AXIS = new Color(210, 215, 225);
    public static final Color CHART_LABEL = TEXT_SUBTLE;
    public static final Color CHART_AREA_FILL = new Color(43, 103, 246, 36);

    // ----- Typography -----
    public static final Font FONT_UI_13 = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_UI_13_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_UI_14 = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_UI_16 = new Font("Segoe UI", Font.PLAIN, 16);
}

