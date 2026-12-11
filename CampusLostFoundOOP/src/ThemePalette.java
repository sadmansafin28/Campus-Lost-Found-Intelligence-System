package campuslostfound;

/**
 * Holds the responsive Mobile & PC Progressive Web App (HTML5 + CSS3 + JS)
 * served by WebPortalServer. Adapts cleanly between desktop sidebar layout
 * and mobile touch-friendly bottom navigation bar.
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

    /**
     * Applies a clean flat underline tab bar look to a JTabbedPane.
     */
    public static void styleModernTabbedPane(final JTabbedPane tabbedPane) {
        tabbedPane.setFont(FONT_LABEL);
        tabbedPane.setBackground(CARD_WHITE);
        tabbedPane.setForeground(TEXT_DARK);
        tabbedPane.setFocusable(false);
        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(10, 16, 10, 16);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                tabAreaInsets = new Insets(4, 12, 0, 12);
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }

            @Override
            protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
                g.setColor(CARD_WHITE);
                g.fillRect(0, 0, tabPane.getWidth(), calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight));
                g.setColor(BORDER_LIGHT);
                int yLine = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight) - 1;
                g.drawLine(0, yLine, tabPane.getWidth(), yLine);
                super.paintTabArea(g, tabPlacement, selectedIndex);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(CARD_WHITE);
                g2.fillRect(x, y, w, h - 1);
                if (isSelected) {
                    g2.setColor(PRIMARY_BLUE);
                    g2.fillRect(x + 6, y + h - 2, w - 12, 2);
                }
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
                // Intentionally clean borderless flat tabs
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect,
                                               boolean isSelected) {
                // Suppress retro dashed focus rectangle
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                // Content area uses BG_LIGHT directly
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                     int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                g.setFont(isSelected ? FONT_LABEL : FONT_BODY);
                g.setColor(isSelected ? TEXT_DARK : TEXT_MUTED);
                if (g instanceof Graphics2D) {
                    ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                }
                g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            }
        });
    }

    /**
     * Hides the tab strip of a JTabbedPane completely. The pane still switches
     * content normally (setSelectedIndex), but navigation is done only through
     * the sidebar, so the top tab bar is not drawn or given any space.
     */
    public static void hideTabStrip(final JTabbedPane tabbedPane) {
        tabbedPane.setFocusable(false);
        tabbedPane.setBackground(BG_LIGHT);
        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(0, 0, 0, 0);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                tabAreaInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }

            @Override
            protected int calculateTabAreaHeight(int tabPlacement, int horizRunCount, int maxTabHeight) {
                return 0;
            }

            @Override
            protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
                // No tab strip
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                // No border
            }
        });
    }

    /**
     * Draws the project logo: a location pin whose head holds a
     * circular return arrow, i.e. a lost item that finds its way back to its owner.
     * Designed on a 128 x 128 grid so it stays crisp from 16 px icons to large banners.
     * The same geometry is used for the web portal's /icon.svg.
     */
    public static void drawCampusEmblem(Graphics2D g, int x, int y, int size) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(size / 128.0, size / 128.0);

        // Tile
        g2.setPaint(new GradientPaint(0, 0, new Color(34, 20, 58), 128, 128, new Color(8, 5, 14)));
        g2.fill(new RoundRectangle2D.Double(0, 0, 128, 128, 60, 60));
        g2.setColor(new Color(255, 255, 255, 22));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Double(1, 1, 126, 126, 58, 58));

        // Pin silhouette
        Path2D.Double tail = new Path2D.Double();
        tail.moveTo(64, 110);
        tail.curveTo(56, 98, 40, 78, 36, 62);
        tail.lineTo(92, 62);
        tail.curveTo(88, 78, 72, 98, 64, 110);
        tail.closePath();
        Area pin = new Area(new Ellipse2D.Double(34, 22, 60, 60));
        pin.add(new Area(tail));
        g2.setColor(Color.WHITE);
        g2.fill(pin);

        // Return arrow ring inside the pin head
        g2.setColor(BRAND_TEAL);
        g2.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(49, 37, 30, 30, 0, -290, Arc2D.OPEN));
        Path2D.Double head = new Path2D.Double();
        head.moveTo(78.5, 41.5);
        head.lineTo(71.3, 31.0);
        head.lineTo(66.6, 44.6);
        head.closePath();
        g2.fill(head);

        // Centre dot = the item
        g2.fill(new Ellipse2D.Double(59.5, 47.5, 9, 9));
        g2.dispose();
    }

    /**
     * Renders the logo into window icon images (taskbar, title bar, Alt+Tab).
     */
    public static List<Image> createAppIconImages() {
        List<Image> icons = new ArrayList<Image>();
        int[] sizes = {16, 20, 24, 32, 40, 48, 64, 128, 256};
        for (int s : sizes) {
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            drawCampusEmblem(g2, 0, 0, s);
            g2.dispose();
            icons.add(img);
        }
        return icons;
    }

    /**
     * Small reusable component that paints the logo at a fixed size.
     */
    public static JComponent createLogoComponent(final int size) {
        JComponent c = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                drawCampusEmblem((Graphics2D) g, 0, (getHeight() - size) / 2, size);
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        c.setMinimumSize(new Dimension(size, size));
        c.setMaximumSize(new Dimension(size, size));
        return c;
    }

    /**
     * Draws a circular avatar badge with user initials.
     */
    public static JPanel createUserAvatarBadge(final String fullName, final Color bgColor) {
        JPanel avatar = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int s = Math.min(getWidth(), getHeight()) - 2;
                g2.setColor(bgColor);
                g2.fillOval(1, 1, s, s);

                g2.setColor(new Color(255, 255, 255, 110));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(1, 1, s, s);

                String initials = extractInitials(fullName);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font(UI_FONT_FAMILY, Font.BOLD, Math.max(11, s / 3)));
                FontMetrics fm = g2.getFontMetrics();
                int tx = 1 + (s - fm.stringWidth(initials)) / 2;
                int ty = 1 + ((s - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(initials, tx, ty);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(38, 38));
        return avatar;
    }
private static String extractInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "U";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    static Color blend(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /**
     * Rounded input border with an optional soft focus ring.
     */
    private static class RoundedFieldBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final Color color;
        private final boolean focused;

        RoundedFieldBorder(Color color, boolean focused) {
            this.color = color;
            this.focused = focused;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color parentBg = c.getParent() != null ? c.getParent().getBackground() : CARD_WHITE;
            // mask square corners so the field reads as rounded
            g2.setColor(parentBg);
            Area outside = new Area(new Rectangle(x, y, w, h));
            outside.subtract(new Area(new RoundRectangle2D.Double(x, y, w - 1, h - 1, 10, 10)));
            g2.fill(outside);
            if (focused) {
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                g2.setStroke(new BasicStroke(3f));
                g2.draw(new RoundRectangle2D.Double(x + 1.5, y + 1.5, w - 4, h - 4, 9, 9));
            }
            g2.setColor(color);
            g2.setStroke(new BasicStroke(focused ? 1.4f : 1f));
            g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 2, h - 2, 10, 10));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(7, 11, 7, 11);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(7, 11, 7, 11);
            return insets;
        }
    }

    /**
     * Custom rounded JButton supporting both solid and outline modern styles.
     */
    private static class ModernButton extends JButton {
        private static final long serialVersionUID = 1L;

        private Color baseColor;
        private Color textColor;
        private final boolean outline;
        private boolean hovered = false;
        private boolean pressed = false;
        boolean ghost = false;

        ModernButton(String text, Color baseColor, Color textColor, boolean outline) {
            super(text);
            this.baseColor = baseColor;
            this.textColor = textColor;
            this.outline = outline;

            setFont(FONT_LABEL);
            setForeground(textColor);
            setBackground(baseColor);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        public void setBackground(Color bg) {
            super.setBackground(bg);
            if (bg != null) {
                this.baseColor = bg;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = 8;

            if (!isEnabled()) {
                g2.setColor(new Color(36, 28, 56));
                g2.fillRoundRect(0, 0, w, h, arc, arc);
                g2.setColor(new Color(110, 98, 138));
            } else if (ghost) {
                g2.setColor(pressed ? new Color(52, 38, 82)
                        : (hovered ? new Color(36, 28, 56) : CARD_WHITE));
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
                g2.setColor(hovered ? new Color(78, 62, 112) : BORDER_LIGHT);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
                g2.setColor(getForeground());
            } else if (outline) {
                g2.setColor(pressed ? new Color(52, 38, 82)
                        : (hovered ? SUBTLE_SURFACE : CARD_WHITE));
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
                g2.setColor(hovered ? baseColor : new Color(78, 62, 112));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
                g2.setColor(baseColor);
            } else {
                Color fill = baseColor;
                if (pressed) {
                    fill = blend(baseColor, Color.BLACK, 0.22f);
                } else if (hovered) {
                    fill = blend(baseColor, Color.BLACK, 0.10f);
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, arc, arc);
                g2.setColor(textColor);
            }

            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String label = getText() == null ? "" : getText();
            int tx = (w - fm.stringWidth(label)) / 2;
            int ty = ((h - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(label, tx, ty);
            g2.dispose();
        }
    }
}
final class WebPortalFrontend {
    private WebPortalFrontend() {
    }
    static final String INDEX_HTML = "<!DOCTYPE html>\n"
            + "<html lang=\"en\">\n"
            + "<head>\n"
            + "<meta charset=\"UTF-8\">\n"
            + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"
            + "<meta name=\"theme-color\" content=\"#08060C\">\n"
            + "<link rel=\"manifest\" href=\"/manifest.webmanifest\">\n"
            + "<link rel=\"icon\" href=\"/icon.svg\">\n"
            + "<title>Campus Lost & Found Portal</title>\n"
            + "<style>\n"
            + ":root{--navy:#08060C;--navy2:#2E1A4E;--blue:#9333EA;--indigo:#C084FC;--green:#22A05A;--amber:#D98324;--red:#E14646;--teal:#A855F7;--bg:#0D0A14;--card:#161122;--border:#34284E;--text:#F3F0FA;--muted:#A196B8;--surface:#1E172E;--r:12px;}\n"
            + "*{box-sizing:border-box;font-family:'Segoe UI',system-ui,-apple-system,sans-serif;}\n"
            + "body{margin:0;background:var(--bg);color:var(--text);min-height:100vh;}\n"
            + ".hidden{display:none!important;}\n"
            + "/* Auth View */\n"
            + ".auth-wrap{min-height:100vh;display:flex;align-items:center;justify-content:center;padding:20px;background:var(--bg);}\n"
            + ".auth-shell{width:100%;max-width:900px;background:var(--card);border-radius:18px;overflow:hidden;display:grid;grid-template-columns:1fr 1.15fr;border:1px solid var(--border);box-shadow:0 12px 40px rgba(0,0,0,.45);}\n"
            + ".auth-brand{background:radial-gradient(circle at 100% 100%,rgba(168,85,247,.28),transparent 55%),var(--navy);color:#fff;padding:34px 28px;display:flex;flex-direction:column;justify-content:space-between;}\n"
            + ".auth-brand h1{margin:14px 0 8px;font-size:24px;line-height:1.25;}\n"
            + ".auth-brand p{color:#B7A5DA;font-size:13.5px;line-height:1.5;margin:0;}\n"
            + ".auth-points{margin:20px 0;padding:0;list-style:none;font-size:13px;color:#D6C8F0;}\n"
            + ".auth-points li{margin:9px 0;}\n"
            + ".auth-form{padding:28px;}\n"
            + ".seg-tabs{display:flex;gap:8px;margin-bottom:18px;background:var(--surface);padding:4px;border-radius:10px;}\n"
            + ".seg-tabs button{flex:1;border:none;background:transparent;padding:9px;border-radius:8px;font-weight:700;color:var(--muted);cursor:pointer;}\n"
            + ".seg-tabs button.active{background:var(--navy2);color:#fff;box-shadow:0 2px 6px rgba(0,0,0,.45);}\n"
            + "label.fld-lbl{display:block;font-size:12px;font-weight:700;margin:10px 0 4px;color:var(--text);}\n"
            + "input,select,textarea{width:100%;padding:10px 12px;border:1px solid var(--border);border-radius:9px;font-size:13.5px;outline:none;background:var(--surface);color:var(--text);}\n"
            + "input:focus,select:focus,textarea:focus{border-color:var(--blue);box-shadow:0 0 0 3px rgba(168,85,247,.28);}\n"
            + ".btn{border:none;border-radius:8px;padding:10px 15px;font-weight:600;font-size:13px;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;gap:6px;transition:.15s;}\n"
            + ".btn-primary{background:var(--blue);color:#fff;}.btn-primary:hover{background:#7E22CE;}\n"
            + ".btn-green{background:var(--green);color:#fff;}.btn-amber{background:var(--surface);color:var(--text);border:1px solid var(--border);}.btn-amber:hover{background:var(--navy2);}\n"
            + ".btn-red{background:var(--red);color:#fff;}.btn-indigo{background:var(--surface);color:var(--text);border:1px solid var(--border);}.btn-indigo:hover{background:var(--navy2);}\n"
            + ".btn-outline{background:var(--surface);color:var(--text);border:1px solid var(--border);}.btn-outline:hover{background:var(--navy2);}\n"
            + ".err-box{background:#40141E;border:1px solid #782834;color:#FC8C8C;border-radius:8px;padding:9px 12px;font-size:12.5px;font-weight:600;margin:10px 0;}\n"
            + "/* App Shell */\n"
            + ".app-shell{display:flex;min-height:100vh;}\n"
            + ".sidebar{width:236px;background:var(--navy);color:#fff;padding:18px 14px;display:flex;flex-direction:column;justify-content:space-between;position:sticky;top:0;height:100vh;}\n"
            + ".brand-mini{display:flex;align-items:center;gap:10px;padding:4px 6px 16px;border-bottom:1px solid rgba(255,255,255,.12);}\n"
            + ".nav-list{display:flex;flex-direction:column;gap:6px;margin-top:16px;}\n"
            + ".nav-btn{border:none;background:transparent;color:#D6C8F0;text-align:left;padding:10px 12px;border-radius:9px;font-size:13.5px;font-weight:500;cursor:pointer;display:flex;justify-content:space-between;align-items:center;}\n"
            + ".nav-btn:hover{background:rgba(168,85,247,.16);color:#fff;}\n"
            + ".nav-btn.active{background:var(--navy2);color:#fff;box-shadow:inset 3px 0 0 var(--teal);}\n"
            + ".main-area{flex:1;display:flex;flex-direction:column;min-width:0;}\n"
            + ".topbar{background:var(--card);border-bottom:1px solid var(--border);padding:12px 22px;display:flex;align-items:center;justify-content:space-between;gap:12px;position:sticky;top:0;z-index:20;}\n"
            + ".content{padding:20px 22px;max-width:1280px;width:100%;margin:0 auto;}\n"
            + ".kpi-grid{display:grid;grid-template-columns:repeat(5,1fr);gap:14px;margin-bottom:18px;}\n"
            + ".card{background:var(--card);border:1px solid var(--border);border-radius:var(--r);padding:16px 18px;box-shadow:0 1px 2px rgba(0,0,0,.3);}\n"
            + ".kpi{border-top-color:var(--border)!important;}\n"
            + ".kpi .lbl{font-size:11.5px;font-weight:600;color:var(--muted);text-transform:uppercase;letter-spacing:.04em;}\n"
            + ".kpi .val{font-size:26px;font-weight:700;margin-top:4px;color:var(--text)!important;}\n"
            + ".grid-2{display:grid;grid-template-columns:1fr 1fr;gap:16px;}\n"
            + ".pill{display:inline-block;padding:3px 10px;border-radius:999px;font-size:11px;font-weight:700;}\n"
            + ".p-lost{background:#48300E;color:#FCBE5A;}.p-found{background:#0E3E2E;color:#50DCA0;}\n"
            + ".p-active{background:#3A2064;color:#C496FF;}.p-resolved,.p-approved{background:#124026;color:#5ADC82;}\n"
            + ".p-pending{background:#48300E;color:#FCBE5A;}.p-rejected{background:#501820;color:#FC8282;}\n"
            + "table{width:100%;border-collapse:collapse;font-size:13px;}\n"
            + "th{text-align:left;padding:10px;background:var(--surface);color:#BEB2D7;font-size:12px;font-weight:600;border-bottom:1px solid var(--border);}\n"
            + "td{padding:10px;border-bottom:1px solid var(--border);vertical-align:middle;}\n"
            + ".item-cards{display:none;flex-direction:column;gap:10px;}\n"
            + ".m-card{background:var(--card);border:1px solid var(--border);border-radius:12px;padding:13px;}\n"
            + ".bottom-nav{display:none;position:fixed;bottom:0;left:0;right:0;background:var(--card);border-top:1px solid var(--border);z-index:30;padding:6px 4px;justify-content:space-around;}\n"
            + ".bottom-nav button{border:none;background:none;color:var(--muted);font-size:11px;font-weight:700;display:flex;flex-direction:column;align-items:center;gap:2px;padding:4px 8px;cursor:pointer;}\n"
            + ".bottom-nav button.active{color:var(--blue);}\n"
            + ".modal-bg{position:fixed;inset:0;background:rgba(0,0,0,.7);display:flex;align-items:center;justify-content:center;padding:16px;z-index:50;}\n"
            + ".modal{background:var(--card);border:1px solid var(--border);border-radius:16px;max-width:520px;width:100%;max-height:90vh;overflow:auto;padding:20px;box-shadow:0 20px 50px rgba(0,0,0,.25);}\n"
            + ".toast{position:fixed;top:18px;right:18px;background:var(--navy);color:#fff;padding:11px 16px;border-radius:10px;font-weight:600;font-size:13px;z-index:60;box-shadow:0 10px 25px rgba(0,0,0,.5);}\n"
            + ".bar-row{display:flex;align-items:center;gap:10px;margin:8px 0;font-size:12px;}\n"
            + ".bar-track{flex:1;height:12px;background:var(--surface);border-radius:99px;overflow:hidden;display:flex;}\n"
            + "@media(max-width:900px){.kpi-grid{grid-template-columns:repeat(2,1fr);}.grid-2{grid-template-columns:1fr;}}\n"
            + "@media(max-width:768px){\n"
            + "  .auth-shell{grid-template-columns:1fr;}.auth-brand{display:none;}\n"
            + "  .sidebar{display:none;}.bottom-nav{display:flex;}\n"
            + "  .content{padding:14px 14px 78px;}.topbar{padding:10px 14px;}\n"
            + "  .desktop-table{display:none;}.item-cards{display:flex;}\n"
            + "}\n"
            + "</style>\n"
            + "</head>\n"
            + "<body>\n"
            + "<div id=\"toast\" class=\"toast hidden\"></div>\n"
            + "\n"
            + "<!-- AUTH SCREEN -->\n"
            + "<div id=\"authView\" class=\"auth-wrap\">\n"
            + "  <div class=\"auth-shell\">\n"
            + "    <div class=\"auth-brand\">\n"
            + "      <div>\n"
            + "        <img src=\"/icon.svg\" width=\"48\" height=\"48\" alt=\"Logo\">\n"
            + "        <h1>Campus Lost &amp; Found<br>Mobile &amp; PC Portal</h1>\n"
            + "        <p>Synchronized in real time with the Campus Lost &amp; Found Desktop App.</p>\n"
            + "        <ul class=\"auth-points\">\n"
            + "          <li>&#10003; Works on Android, iPhone, Tablet &amp; PC</li>\n"
            + "          <li>&#10003; Smart Lost vs Found Matching (0&ndash;100%)</li>\n"
            + "          <li>&#10003; Ownership Verification &amp; Claims Desk</li>\n"
            + "          <li>&#10003; Installable as Home-Screen App (PWA)</li>\n"
            + "        </ul>\n"
            + "      </div>\n"
            + "    </div>\n"
            + "    <div class=\"auth-form\">\n"
            + "      <div class=\"seg-tabs\">\n"
            + "        <button id=\"tabLoginBtn\" class=\"active\" onclick=\"switchAuthTab('login')\">Sign In</button>\n"
            + "        <button id=\"tabRegBtn\" onclick=\"switchAuthTab('register')\">Create Account</button>\n"
            + "      </div>\n"
            + "      <div id=\"authError\" class=\"err-box hidden\"></div>\n"
            + "      <form id=\"loginForm\" onsubmit=\"submitLogin(event)\">\n"
            + "        <label class=\"fld-lbl\">Username</label>\n"
            + "        <input id=\"lUser\" required placeholder=\"Enter your username\">\n"
            + "        <label class=\"fld-lbl\">Password</label>\n"
            + "        <input id=\"lPass\" type=\"password\" required placeholder=\"Enter password\">\n"
            + "        <div style=\"margin-top:16px;display:flex;flex-direction:column;gap:8px;\">\n"
            + "          <button class=\"btn btn-primary\" type=\"submit\">Sign In</button>\n"
            + "        </div>\n"
            + "      </form>\n"
            + "      <form id=\"regForm\" class=\"hidden\" onsubmit=\"submitRegister(event)\">\n"
            + "        <div class=\"grid-2\" style=\"gap:8px;\">\n"
            + "          <div><label class=\"fld-lbl\">Full Name *</label><input id=\"rName\" required></div>\n"
            + "          <div><label class=\"fld-lbl\">Student ID *</label><input id=\"rId\" required></div>\n"
            + "          <div><label class=\"fld-lbl\">Department *</label><input id=\"rDept\" required></div>\n"
            + "          <div><label class=\"fld-lbl\">Program</label><input id=\"rProg\" placeholder=\"BSc in CSE\"></div>\n"
            + "          <div><label class=\"fld-lbl\">Email</label><input id=\"rEmail\"></div>\n"
            + "          <div><label class=\"fld-lbl\">Username *</label><input id=\"rUser\" required></div>\n"
            + "          <div><label class=\"fld-lbl\">Password (6+) *</label><input id=\"rPass\" type=\"password\" required></div>\n"
            + "          <div><label class=\"fld-lbl\">Confirm *</label><input id=\"rConf\" type=\"password\" required></div>\n"
            + "        </div>\n"
            + "        <button class=\"btn btn-green\" style=\"width:100%;margin-top:14px;\" type=\"submit\">Register &amp; Sign In</button>\n"
            + "      </form>\n"
            + "    </div>\n"
            + "  </div>\n"
            + "</div>\n"
            + "\n"
            + "<!-- MAIN APP VIEW -->\n"
            + "<div id=\"appView\" class=\"app-shell hidden\">\n"
            + "  <aside class=\"sidebar\">\n"
            + "    <div>\n"
            + "      <div class=\"brand-mini\"><img src=\"/icon.svg\" width=\"34\" height=\"34\" alt=\"\"><div><div style=\"font-weight:700;font-size:13.5px;white-space:nowrap;\">Campus Lost &amp; Found</div><div style=\"font-size:11px;color:#B7A5DA;\">Mobile &amp; PC Portal</div></div></div>\n"
            + "      <div class=\"nav-list\">\n"
            + "        <button class=\"nav-btn active\" data-view=\"dash\" onclick=\"showView('dash')\">Dashboard</button>\n"
            + "        <button class=\"nav-btn\" data-view=\"report\" onclick=\"showView('report')\">Report Lost / Found</button>\n"
            + "        <button class=\"nav-btn\" data-view=\"browse\" onclick=\"showView('browse')\">Browse &amp; Search</button>\n"
            + "        <button class=\"nav-btn\" data-view=\"matches\" onclick=\"showView('matches')\">Smart Matcher</button>\n"
            + "        <button class=\"nav-btn\" data-view=\"claims\" onclick=\"showView('claims')\">Claims Desk</button>\n"
            + "        <button class=\"nav-btn\" data-view=\"alerts\" onclick=\"showView('alerts')\">Alerts <span id=\"navAlertCnt\" class=\"pill p-pending\">0</span></button>\n"
            + "      </div>\n"
            + "    </div>\n"
            + "    <div style=\"font-size:11.5px;color:#B7A5DA;border-top:1px solid rgba(255,255,255,.12);padding-top:12px;\">\n"
            + "      <div id=\"sideUserName\" style=\"font-weight:700;color:#fff;\"></div>\n"
            + "      <div id=\"sideUserRole\"></div>\n"
            + "    </div>\n"
            + "  </aside>\n"
            + "\n"
            + "  <div class=\"main-area\">\n"
            + "    <header class=\"topbar\">\n"
            + "      <div><strong id=\"pageTitle\" style=\"font-size:16px;\">Dashboard</strong> <span id=\"topRolePill\" class=\"pill p-active\" style=\"margin-left:8px;\"></span></div>\n"
            + "      <div style=\"display:flex;gap:8px;align-items:center;\">\n"
            + "        <button class=\"btn btn-outline\" onclick=\"downloadCsv()\">CSV</button>\n"
            + "        <button class=\"btn btn-outline\" onclick=\"showView('alerts')\">Alerts (<span id=\"topAlertCnt\">0</span>)</button>\n"
            + "        <button class=\"btn btn-outline\" style=\"color:var(--red)\" onclick=\"logout()\">Log out</button>\n"
            + "      </div>\n"
            + "    </header>\n"
            + "\n"
