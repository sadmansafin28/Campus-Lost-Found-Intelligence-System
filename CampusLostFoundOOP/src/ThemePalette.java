package campuslostfound;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.border.AbstractBorder;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;

/**
 * Centralized UI theme constants and modern custom-painted Java Swing component factories.
 * Keeps styling cohesive and polished across LoginFrame, CampusLostFoundGUI, and dialogs.
 */
public final class ThemePalette {

    // ---- Brand / chrome (neutral slate + single accent for a calm, professional look) ----
    public static final Color HEADER_NAVY = new Color(237, 233, 254);    // light lavender: titles on dark surfaces
    public static final Color HEADER_NAVY_END = new Color(20, 14, 32);
    public static final Color SIDEBAR_NAVY = new Color(8, 6, 12);
    public static final Color SIDEBAR_HOVER = new Color(28, 20, 44);
    public static final Color SIDEBAR_ACTIVE = new Color(147, 51, 234);
    public static final Color SIDEBAR_ACTIVE_BG = new Color(46, 26, 78);
    public static final Color SIDEBAR_TEXT = new Color(214, 200, 240);
    public static final Color SIDEBAR_CAPTION = new Color(130, 112, 165);

    public static final Color BRAND_TEAL = new Color(168, 85, 247);      // logo accent (purple)
    public static final Color BRAND_TEAL_DARK = new Color(126, 34, 206);

    public static final Color BG_LIGHT = new Color(13, 10, 20);
    public static final Color CARD_WHITE = new Color(22, 17, 34);
    public static final Color SUBTLE_SURFACE = new Color(30, 23, 46);
    public static final Color BORDER_LIGHT = new Color(52, 40, 78);
    public static final Color BORDER_FOCUS = new Color(168, 85, 247);

    public static final Color PRIMARY_BLUE = new Color(147, 51, 234);   // primary purple
    public static final Color SECONDARY_SLATE = new Color(167, 150, 200);
    public static final Color SUCCESS_GREEN = new Color(34, 160, 90);
    public static final Color WARNING_AMBER = new Color(217, 131, 36);
    public static final Color DANGER_RED = new Color(225, 70, 70);
    public static final Color INDIGO_ACCENT = new Color(192, 132, 252);

    public static final Color TEXT_DARK = new Color(243, 240, 250);
    public static final Color TEXT_MUTED = new Color(161, 150, 184);
    public static final Color HEADER_SUBTITLE = new Color(167, 150, 200);

    public static final String UI_FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(UI_FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_HERO = new Font(UI_FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_SECTION = new Font(UI_FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_LABEL = new Font(UI_FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY = new Font(UI_FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font(UI_FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_STAT_VALUE = new Font(UI_FONT_FAMILY, Font.BOLD, 26);

    private ThemePalette() {
    }

    /**
     * Installs clean typography and dialog defaults into UIManager.
     */
    public static void applyGlobalUiDefaults() {
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_LABEL);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_LABEL);
        UIManager.put("OptionPane.background", CARD_WHITE);
        UIManager.put("OptionPane.messageForeground", TEXT_DARK);
        UIManager.put("Panel.background", BG_LIGHT);
        UIManager.put("Panel.foreground", TEXT_DARK);
        UIManager.put("Label.foreground", TEXT_DARK);
        UIManager.put("CheckBox.background", CARD_WHITE);
        UIManager.put("CheckBox.foreground", TEXT_DARK);
        UIManager.put("TextField.background", SUBTLE_SURFACE);
        UIManager.put("TextField.foreground", TEXT_DARK);
        UIManager.put("TextField.caretForeground", INDIGO_ACCENT);
        UIManager.put("PasswordField.background", SUBTLE_SURFACE);
        UIManager.put("PasswordField.foreground", TEXT_DARK);
        UIManager.put("PasswordField.caretForeground", INDIGO_ACCENT);
        UIManager.put("TextArea.background", SUBTLE_SURFACE);
        UIManager.put("TextArea.foreground", TEXT_DARK);
        UIManager.put("TextArea.caretForeground", INDIGO_ACCENT);
        UIManager.put("TextArea.selectionBackground", PRIMARY_BLUE);
        UIManager.put("TextArea.selectionForeground", Color.WHITE);
        UIManager.put("TextField.selectionBackground", PRIMARY_BLUE);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.background", SUBTLE_SURFACE);
        UIManager.put("ComboBox.foreground", TEXT_DARK);
        UIManager.put("ComboBox.selectionBackground", PRIMARY_BLUE);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.buttonBackground", SUBTLE_SURFACE);
        UIManager.put("List.background", SUBTLE_SURFACE);
        UIManager.put("List.foreground", TEXT_DARK);
        UIManager.put("List.selectionBackground", PRIMARY_BLUE);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("Table.background", CARD_WHITE);
        UIManager.put("Table.foreground", TEXT_DARK);
        UIManager.put("ScrollPane.background", BG_LIGHT);
        UIManager.put("Viewport.background", CARD_WHITE);
        UIManager.put("Button.background", SUBTLE_SURFACE);
        UIManager.put("Button.foreground", TEXT_DARK);
        UIManager.put("ToolTip.background", SUBTLE_SURFACE);
        UIManager.put("ToolTip.foreground", TEXT_DARK);
        UIManager.put("Spinner.background", SUBTLE_SURFACE);
        UIManager.put("Spinner.foreground", TEXT_DARK);
        UIManager.put("Separator.foreground", BORDER_LIGHT);
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
    }
