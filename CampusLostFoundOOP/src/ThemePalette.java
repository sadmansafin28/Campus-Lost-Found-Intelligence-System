// =========================================================================
    // TAB 3: BROWSE ALL REPORTS
    // =========================================================================

    private JPanel createBrowseReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(ThemePalette.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(12, 12));

        JPanel headerPanel = new JPanel(new BorderLayout(2, 4));
        headerPanel.setBackground(ThemePalette.CARD_WHITE);
        JLabel title = new JLabel("All Submitted Reports");
        title.setFont(ThemePalette.FONT_SECTION);
        title.setForeground(ThemePalette.HEADER_NAVY);
        JLabel note = new JLabel("Double-click a row or select one to view full details, submit an ownership claim, export CSV, or resolve.");
        note.setFont(ThemePalette.FONT_BODY);
        note.setForeground(ThemePalette.TEXT_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(note, BorderLayout.SOUTH);

        browseTableModel = ThemePalette.createReadOnlyTableModel(REPORT_TABLE_COLUMNS);
        browseTable = ThemePalette.createStyledTable(browseTableModel);
        browseTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    updateBrowseInspector();
                }
            }
        });
        browseTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && browseTable.getSelectedRow() >= 0) {
                    handleViewDetails(browseTable, browseTableModel);
                }
            }
        });
        JScrollPane tableScroll = ThemePalette.createModernScrollPane(browseTable);

        // Live Quick Item Inspector card on right of split pane
        JPanel inspectorCard = new JPanel(new BorderLayout(8, 8));
        inspectorCard.setBackground(ThemePalette.SUBTLE_SURFACE);
        inspectorCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemePalette.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        inspectorCard.setPreferredSize(new Dimension(265, 0));

        lblInspectorTitle = new JLabel("Quick Item Preview");
        lblInspectorTitle.setFont(ThemePalette.FONT_LABEL);
        lblInspectorTitle.setForeground(ThemePalette.HEADER_NAVY);

        lblInspectorPhoto = new JLabel(ItemImageHelper.createPlaceholderIcon("Select a Report", "Photo & details appear here", 230, 145));
        lblInspectorPhoto.setHorizontalAlignment(SwingConstants.CENTER);

        txtInspectorBody = new JTextArea("Click any row in the table to inspect item description, reporter, photo, and custody note.");
        txtInspectorBody.setEditable(false);
        txtInspectorBody.setLineWrap(true);
        txtInspectorBody.setWrapStyleWord(true);
        txtInspectorBody.setFont(ThemePalette.FONT_SMALL);
        txtInspectorBody.setBackground(ThemePalette.SUBTLE_SURFACE);
        txtInspectorBody.setForeground(ThemePalette.TEXT_DARK);
        JScrollPane inspectorScroll = ThemePalette.createModernScrollPane(txtInspectorBody);

        JPanel inspectorTop = new JPanel(new BorderLayout(6, 6));
        inspectorTop.setBackground(ThemePalette.SUBTLE_SURFACE);
        inspectorTop.add(lblInspectorTitle, BorderLayout.NORTH);
        inspectorTop.add(lblInspectorPhoto, BorderLayout.CENTER);

        inspectorCard.add(inspectorTop, BorderLayout.NORTH);
        inspectorCard.add(inspectorScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, inspectorCard);
        splitPane.setResizeWeight(0.75);
        splitPane.setBorder(null);
