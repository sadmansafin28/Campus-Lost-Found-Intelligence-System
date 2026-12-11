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
 /**
     * Creates a modern rounded white card with subtle shadow border.
     */
    public static JPanel createWhiteCardPanel(LayoutManager layout) {
        return createRoundedCardPanel(layout, 12, CARD_WHITE, BORDER_LIGHT, 16, 18);
    }

    public static JPanel createRoundedCardPanel(LayoutManager layout, final int arc,
                                                final Color bgColor, final Color borderColor,
                                                int padV, int padH) {
        JPanel card = new JPanel(layout) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Soft subtle elevation shadow
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fill(new RoundRectangle2D.Double(1, 2, w - 2, h - 2, arc, arc));

                // Card surface
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Double(0, 0, w - 2, h - 3, arc, arc));

                // Crisp hairline border
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 3, h - 4, arc, arc));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV + 2, padH));
        return card;
    }

    /**
     * Creates a sleek rounded primary action button with smooth hover/pressed states.
     */
    public static JButton createActionButton(String text, final Color bgColor) {
        // Secondary/neutral actions render as quiet ghost buttons so each screen keeps
        // one clear primary action instead of a row of competing colours.
        if (SECONDARY_SLATE.equals(bgColor) || INDIGO_ACCENT.equals(bgColor) || WARNING_AMBER.equals(bgColor)) {
            JButton ghost = createGhostButton(text);
            ghost.setFont(FONT_LABEL);
            ghost.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
            return ghost;
        }
        final ModernButton btn = new ModernButton(text, bgColor, Color.WHITE, false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return btn;
    }

    /**
     * Creates a sleek rounded outline button with subtle hover tint.
     */
    public static JButton createOutlineButton(String text, final Color accentColor) {
        final ModernButton btn = new ModernButton(text, accentColor, accentColor, true);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    /**
     * Creates a quiet "ghost" button for toolbars: transparent fill, hairline border,
     * dark text, light hover tint. Text color follows setForeground().
     */
    public static JButton createGhostButton(String text) {
        final ModernButton btn = new ModernButton(text, BORDER_LIGHT, TEXT_DARK, true);
        btn.ghost = true;
        btn.setForeground(TEXT_DARK);
        btn.setFont(new Font(UI_FONT_FAMILY, Font.PLAIN, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        return btn;
    }

    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_DARK);
        return label;
    }

    public static JTextField createInputField() {
        JTextField field = new JTextField();
        styleTextField(field);
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleTextField(field);
        return field;
    }

    private static void styleTextField(final JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(SUBTLE_SURFACE);
        field.setCaretColor(PRIMARY_BLUE);

        final Border normalBorder = new RoundedFieldBorder(new Color(78, 62, 112), false);
        final Border focusBorder = new RoundedFieldBorder(BORDER_FOCUS, true);
        field.setBorder(normalBorder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
    }

    public static void styleComboBox(JComboBox<String> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_DARK);
        combo.setBackground(SUBTLE_SURFACE);
        combo.setBorder(BorderFactory.createLineBorder(new Color(78, 62, 112)));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 32));
    }

    public static DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(38, 29, 58));
        table.setShowGrid(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 12));
        table.getTableHeader().setBackground(SUBTLE_SURFACE);
        table.getTableHeader().setForeground(SECONDARY_SLATE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        table.getTableHeader().setReorderingAllowed(false);

        table.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setText(value == null ? "" : value.toString());
                setFont(new Font(UI_FONT_FAMILY, Font.BOLD, 12));
                setForeground(SECONDARY_SLATE);
                setBackground(SUBTLE_SURFACE);
                setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)));
                return this;
            }
        });
        table.setSelectionBackground(new Color(62, 36, 104));
        table.setSelectionForeground(TEXT_DARK);

        BadgeCellRenderer renderer = new BadgeCellRenderer();
        table.setDefaultRenderer(Object.class, renderer);
        return table;
    }

    /**
     * Wraps a component in a clean border-styled JScrollPane with slim modern scrollbars.
     */
    public static JScrollPane createModernScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        scroll.getViewport().setBackground(CARD_WHITE);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    public static void styleScrollBar(JScrollBar bar) {
        if (bar == null) {
            return;
        }
        bar.setPreferredSize(new Dimension(9, 9));
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(88, 70, 128);
                this.thumbDarkShadowColor = new Color(126, 105, 170);
                this.trackColor = SUBTLE_SURFACE;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(SUBTLE_SURFACE);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDragging || isThumbRollover()
                        ? new Color(126, 105, 170)
                        : new Color(88, 70, 128));
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                        Math.max(4, thumbBounds.width - 4), Math.max(4, thumbBounds.height - 4), 8, 8);
                g2.dispose();
            }
        });
    }
