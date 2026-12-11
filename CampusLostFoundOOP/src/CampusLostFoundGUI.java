package campuslostfound;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
/**
 * Main Java Swing graphical interface for the Campus Lost and Found Intelligent System.
 * <p>
 * Uses standard Java Swing components only (JFrame, JPanel, JLabel, JTextField,
 * JTextArea, JButton, JComboBox, JTable, JScrollPane, JTabbedPane, JOptionPane,
 * BorderLayout, GridLayout, FlowLayout, DefaultTableModel).
 */
public class CampusLostFoundGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    // --- Color Palette (Navy Sidebar + Light Grey Workspace + Blue Action Buttons) ---
    private static final Color COLOR_HEADER_NAVY = new Color(16, 42, 67);
    private static final Color COLOR_SIDEBAR_NAVY = new Color(24, 52, 94);
    private static final Color COLOR_SIDEBAR_ACTIVE = new Color(37, 99, 235);
    private static final Color COLOR_BG_LIGHT = new Color(243, 246, 250);
    private static final Color COLOR_CARD_WHITE = Color.WHITE;
    private static final Color COLOR_BORDER_LIGHT = new Color(214, 222, 232);
    private static final Color COLOR_PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color COLOR_SECONDARY_SLATE = new Color(100, 116, 139);
    private static final Color COLOR_SUCCESS_GREEN = new Color(22, 163, 74);
    private static final Color COLOR_WARNING_AMBER = new Color(217, 119, 6);
    private static final Color COLOR_TEXT_DARK = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);

    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    private static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_STAT_VALUE = new Font("SansSerif", Font.BOLD, 30);

    private static final String[] REPORT_TABLE_COLUMNS = {
            "Report ID", "Report Type", "Item Name", "Category", "Location", "Date", "Status"
    };

    private static final String[] MATCH_TABLE_COLUMNS = {
            "Match %", "Lost ID", "Lost Item", "Found ID", "Found Item", "Category", "Score Breakdown"
    };

    // Core backend objects
    private final ReportManager reportManager;
    private final MatchEngine matchEngine;

    // Navigation & tabs
    private JTabbedPane tabbedPane;
    private JButton[] navButtons;

    // Dashboard labels
    private JLabel lblTotalReports;
    private JLabel lblLostItems;
    private JLabel lblFoundItems;
    private JLabel lblResolvedReports;

    // Browse tab components
    private DefaultTableModel browseTableModel;
    private JTable browseTable;

    // Search tab components
    private JTextField txtSearchKeyword;
    private JComboBox<String> cmbSearchFilter;
    private JComboBox<String> cmbSearchCategory;
    private DefaultTableModel searchTableModel;
    private JTable searchTable;
    private JLabel lblSearchStatus;

    // Matching tab components
    private JComboBox<String> cmbMatchTargetReport;
    private DefaultTableModel matchTableModel;
    private JTable matchTable;
    private JLabel lblMatchStatus;
    private ArrayList<MatchResult> currentMatchResults;

    /**
     * Default constructor using the standard data file "campus_lost_found.dat".
     */
    public CampusLostFoundGUI() {
        this(new ReportManager());
    }

    /**
     * Parameterized constructor accepting an existing ReportManager instance.
     *
     * @param reportManager Manager handling storage and search
     */
    public CampusLostFoundGUI(ReportManager reportManager) {
        this.reportManager = reportManager;
        this.matchEngine = new MatchEngine(this.reportManager);
        this.currentMatchResults = new ArrayList<MatchResult>();

        initializeFrame();
        buildMainLayout();
        // Notify user gracefully if a corrupted data file was detected during startup
        final String loadError = reportManager.getLastErrorMessage();
        if (loadError != null && !loadError.isEmpty()) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    JOptionPane.showMessageDialog(
                            CampusLostFoundGUI.this,
                            loadError,
                            "Data Loading Warning",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            });
        }
    }

    private void initializeFrame() {
        setTitle("Campus Lost and Found Intelligent System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG_LIGHT);
    }

    // ==========================================================================
    // UI STYLING HELPERS
    // =========================================================================

    private JPanel createWhiteCardPanel(java.awt.LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(COLOR_CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_LIGHT),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_LABEL);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(COLOR_TEXT_DARK);
        return label;
    }

    private JTextField createInputField() {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_LIGHT),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(230, 236, 244));
        table.setShowGrid(true);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(new Color(236, 242, 250));
        table.getTableHeader().setForeground(COLOR_HEADER_NAVY);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    // =========================================================================
    // MAIN LAYOUT
    // =========================================================================

    private void buildMainLayout() {
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createSidebarPanel(), BorderLayout.WEST);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_LABEL);
        tabbedPane.setBackground(COLOR_BG_LIGHT);

        // Placeholder tab: porer part e real panel diye replace hobe
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Submit Lost", createLostItemPanel());
        tabbedPane.addTab("Submit Found", createFoundItemPanel());
        tabbedPane.addTab("Browse Reports", new JPanel());
        tabbedPane.addTab("Search", new JPanel());
        tabbedPane.addTab("Matches", new JPanel());

        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                updateSidebarHighlight(tabbedPane.getSelectedIndex());
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
        updateSidebarHighlight(0);
    }

    // =========================================================================
    // HEADER & SIDEBAR NAVIGATION
    // =========================================================================

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_HEADER_NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Campus Lost & Found Intelligent System");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("University OOP Desktop Application  |  File Storage & Intelligent Matching");
        subtitle.setFont(FONT_BODY);
        subtitle.setForeground(new Color(191, 219, 254));

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(COLOR_SIDEBAR_NAVY);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JPanel navContainer = new JPanel(new GridLayout(7, 1, 0, 10));
        navContainer.setBackground(COLOR_SIDEBAR_NAVY);

        JLabel menuHeader = new JLabel("NAVIGATION");
        menuHeader.setFont(new Font("SansSerif", Font.BOLD, 11));
        menuHeader.setForeground(new Color(147, 197, 253));
        menuHeader.setBorder(BorderFactory.createEmptyBorder(0, 6, 4, 0));
        navContainer.add(menuHeader);

        String[] labels = {
                "Dashboard",
                "Submit Lost Item",
                "Submit Found Item",
                "Browse All Reports",
                "Search Reports",
                "Intelligent Matcher"
        };

        navButtons = new JButton[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int tabIndex = i;
            JButton btn = createSidebarButton(labels[i]);
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    switchToTab(tabIndex);
                }
            });
            navButtons[i] = btn;
            navContainer.add(btn);
        }

        JLabel footerInfo = new JLabel("<html>Storage: Local File<br><b>campus_lost_found.dat</b></html>");
        footerInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footerInfo.setForeground(new Color(191, 219, 254));
        footerInfo.setBorder(BorderFactory.createEmptyBorder(10, 6, 0, 6));

        sidebar.add(navContainer, BorderLayout.NORTH);
        sidebar.add(footerInfo, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_LABEL);
        button.setForeground(Color.WHITE);
        button.setBackground(COLOR_SIDEBAR_NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void updateSidebarHighlight(int activeIndex) {
        if (navButtons == null) {
            return;
        }
        for (int i = 0; i < navButtons.length; i++) {
            if (i == activeIndex) {
                navButtons[i].setBackground(COLOR_SIDEBAR_ACTIVE);
            } else {
                navButtons[i].setBackground(COLOR_SIDEBAR_NAVY);
            }
        }
    }

    private void switchToTab(int tabIndex) {
        if (tabbedPane != null && tabIndex >= 0 && tabIndex < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(tabIndex);
            updateSidebarHighlight(tabIndex);
        }
    }

    // =========================================================================
    // TAB 0: DASHBOARD
    // =========================================================================

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = createWhiteCardPanel(new BorderLayout(6, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_LABEL);
        lblTitle.setForeground(COLOR_TEXT_MUTED);

        valueLabel.setFont(FONT_STAT_VALUE);
        valueLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(COLOR_BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Welcome banner
        JPanel welcomeCard = createWhiteCardPanel(new BorderLayout(8, 8));
        JLabel welcomeTitle = new JLabel("Welcome to the Campus Lost and Found Intelligent System");
        welcomeTitle.setFont(FONT_SECTION);
        welcomeTitle.setForeground(COLOR_HEADER_NAVY);

        JLabel welcomeDesc = new JLabel(
                "<html>Report lost or found belongings on campus, search saved records, and run the "
                        + "rule-based Intelligent Matcher to connect lost items with potential found items.</html>");
        welcomeDesc.setFont(FONT_BODY);
        welcomeDesc.setForeground(COLOR_TEXT_MUTED);

        welcomeCard.add(welcomeTitle, BorderLayout.NORTH);
        welcomeCard.add(welcomeDesc, BorderLayout.CENTER);

        // Summary statistics cards (4 columns)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 14));
        statsGrid.setBackground(COLOR_BG_LIGHT);

        lblTotalReports = new JLabel("0");
        lblLostItems = new JLabel("0");
        lblFoundItems = new JLabel("0");
        lblResolvedReports = new JLabel("0");

        statsGrid.add(createStatCard("Total Reports", lblTotalReports, COLOR_PRIMARY_BLUE));
        statsGrid.add(createStatCard("Lost Items", lblLostItems, COLOR_WARNING_AMBER));
        statsGrid.add(createStatCard("Found Items", lblFoundItems, COLOR_SUCCESS_GREEN));
        statsGrid.add(createStatCard("Resolved Reports", lblResolvedReports, COLOR_SECONDARY_SLATE));

        // Welcome card on top, statistics cards below
        JPanel topGroup = new JPanel(new BorderLayout(14, 14));
        topGroup.setBackground(COLOR_BG_LIGHT);
        topGroup.add(welcomeCard, BorderLayout.NORTH);
        topGroup.add(statsGrid, BorderLayout.CENTER);

        // Quick actions card
        JPanel quickActionsCard = createWhiteCardPanel(new BorderLayout(10, 10));
        JLabel actionsTitle = new JLabel("Quick Actions");
        actionsTitle.setFont(FONT_SECTION);
        actionsTitle.setForeground(COLOR_TEXT_DARK);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actionButtons.setBackground(COLOR_CARD_WHITE);

        JButton btnQuickLost = createActionButton("Report Lost Item", COLOR_PRIMARY_BLUE);
        btnQuickLost.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchToTab(1);
            }
        });

        JButton btnQuickFound = createActionButton("Report Found Item", COLOR_PRIMARY_BLUE);
        btnQuickFound.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchToTab(2);
            }
        });

        JButton btnQuickBrowse = createActionButton("Browse All Reports", COLOR_SECONDARY_SLATE);
        btnQuickBrowse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchToTab(3);
            }
        });

        actionButtons.add(btnQuickLost);
        actionButtons.add(btnQuickFound);
        actionButtons.add(btnQuickBrowse);

        quickActionsCard.add(actionsTitle, BorderLayout.NORTH);
        quickActionsCard.add(actionButtons, BorderLayout.CENTER);

        // Matching rules info card
        JPanel infoCard = createWhiteCardPanel(new BorderLayout(8, 8));
        JLabel infoTitle = new JLabel("How the Intelligent Rule-Based Matching Works");
        infoTitle.setFont(FONT_SECTION);
        infoTitle.setForeground(COLOR_TEXT_DARK);

        JLabel infoText = new JLabel(
                "<html><ul>"
                        + "<li><b>Category Similarity (35 pts):</b> Exact category match awards 35 points.</li>"
                        + "<li><b>Item Name Similarity (40 pts):</b> Exact match (40), partial match (30), or word overlap.</li>"
                        + "<li><b>Description Similarity (15 pts):</b> Compares important keywords while ignoring common filler words.</li>"
                        + "<li><b>Location Similarity (10 pts):</b> Exact location (10) or partial location match (7).</li>"
                        + "<li><b>Smart Rules:</b> Compares only active Lost vs Found reports and shows matches scoring <b>50% or higher</b>.</li>"
                        + "</ul></html>");
        infoText.setFont(FONT_BODY);
        infoText.setForeground(COLOR_TEXT_DARK);

        infoCard.add(infoTitle, BorderLayout.NORTH);
        infoCard.add(infoText, BorderLayout.CENTER);

        // Bottom section: quick actions on top, info card below
        JPanel bottomSection = new JPanel(new GridLayout(2, 1, 14, 14));
        bottomSection.setBackground(COLOR_BG_LIGHT);
        bottomSection.add(quickActionsCard);
        bottomSection.add(infoCard);

        // Final assembly: welcome and statistics on top, bottom section fills the rest
        panel.add(topGroup, BorderLayout.NORTH);
        panel.add(bottomSection, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 1 & TAB 2: SUBMIT LOST ITEM & SUBMIT FOUND ITEM
    // =========================================================================

    private JPanel createLostItemPanel() {
        ReportFormPanel form = new ReportFormPanel(
                "Submit Lost Item Report",
                "Last Seen Location *",
                "Date Lost (YYYY-MM-DD) *",
                "Submit Lost Report",
                true
        );

        return form.containerPanel;
    }

    private JPanel createFoundItemPanel() {
        ReportFormPanel form = new ReportFormPanel(
                "Submit Found Item Report",
                "Found Location *",
                "Date Found (YYYY-MM-DD) *",
                "Submit Found Report",
                false
        );

        return form.containerPanel;
    }
    /**
     * Reusable form component shared by the Lost Item and Found Item tabs,
     * so the layout and submission logic are written only once.
     */

    private class ReportFormPanel {
        private final JPanel containerPanel;
        private final JTextField txtStudentName;
        private final JTextField txtStudentId;
        private final JTextField txtContactInfo;
        private final JTextField txtItemName;
        private final JComboBox<String> cmbCategory;
        private final JTextField txtLocation;
        private final JTextField txtDate;
        private final JTextArea txtDescription;
        private final boolean isLostForm;


        ReportFormPanel(String heading, String locationLabel, String dateLabel,
                        String submitBtnLabel, boolean isLostForm) {
            this.isLostForm = isLostForm;
            this.containerPanel = new JPanel(new BorderLayout(12, 12));
            this.containerPanel.setBackground(COLOR_BG_LIGHT);
            this.containerPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

            JPanel card = createWhiteCardPanel(new BorderLayout(14, 14));

            // Heading and hint
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(COLOR_CARD_WHITE);
            JLabel lblHeading = new JLabel(heading);
            lblHeading.setFont(FONT_SECTION);
            lblHeading.setForeground(COLOR_HEADER_NAVY);
            JLabel lblHint = new JLabel("Fields marked with * are required. Contact Info is optional. Date format: YYYY-MM-DD");
            lblHint.setFont(FONT_BODY);
            lblHint.setForeground(COLOR_TEXT_MUTED);
            headerPanel.add(lblHeading, BorderLayout.NORTH);
            headerPanel.add(lblHint, BorderLayout.SOUTH);

            // Input fields (7 rows, label + field)
            JPanel fieldsPanel = new JPanel(new GridLayout(7, 2, 12, 10));
            fieldsPanel.setBackground(COLOR_CARD_WHITE);

            txtStudentName = createInputField();
            txtStudentId = createInputField();
            txtContactInfo = createInputField();
            txtItemName = createInputField();
            cmbCategory = new JComboBox<String>(ReportManager.ITEM_CATEGORIES);
            cmbCategory.setFont(FONT_BODY);
            cmbCategory.setBackground(Color.WHITE);
            txtLocation = createInputField();
            txtDate = createInputField();
            txtDate.setToolTipText("Enter date in YYYY-MM-DD format, e.g. 2026-12-04");

            fieldsPanel.add(createFormLabel("Student Name *"));
            fieldsPanel.add(txtStudentName);
            fieldsPanel.add(createFormLabel("Student ID *"));
            fieldsPanel.add(txtStudentId);
            fieldsPanel.add(createFormLabel("Contact Information (Optional)"));
            fieldsPanel.add(txtContactInfo);
            fieldsPanel.add(createFormLabel("Item Name *"));
            fieldsPanel.add(txtItemName);
            fieldsPanel.add(createFormLabel("Category *"));
            fieldsPanel.add(cmbCategory);
            fieldsPanel.add(createFormLabel(locationLabel));
            fieldsPanel.add(txtLocation);
            fieldsPanel.add(createFormLabel(dateLabel));
            fieldsPanel.add(txtDate);

            // Description box
            JPanel descPanel = new JPanel(new BorderLayout(8, 6));
            descPanel.setBackground(COLOR_CARD_WHITE);
            descPanel.add(createFormLabel("Description * (Color, brand, distinguishing marks)"), BorderLayout.NORTH);

            txtDescription = new JTextArea(4, 30);
            txtDescription.setFont(FONT_BODY);
            txtDescription.setLineWrap(true);
            txtDescription.setWrapStyleWord(true);
            txtDescription.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            JScrollPane descScroll = new JScrollPane(txtDescription);
            descScroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER_LIGHT));
            descPanel.add(descScroll, BorderLayout.CENTER);

            // Fields on top, description fills the rest
            JPanel formCenter = new JPanel(new BorderLayout(12, 12));
            formCenter.setBackground(COLOR_CARD_WHITE);
            formCenter.add(fieldsPanel, BorderLayout.NORTH);
            formCenter.add(descPanel, BorderLayout.CENTER);

            // Buttons
            JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttonsPanel.setBackground(COLOR_CARD_WHITE);

            JButton btnClear = createActionButton("Clear Form", COLOR_SECONDARY_SLATE);
            btnClear.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    clearForm();
                }
            });

            JButton btnSubmit = createActionButton(submitBtnLabel, COLOR_PRIMARY_BLUE);
            btnSubmit.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleSubmit();
                }
            });

            buttonsPanel.add(btnClear);
            buttonsPanel.add(btnSubmit);

            card.add(headerPanel, BorderLayout.NORTH);
            card.add(formCenter, BorderLayout.CENTER);
            card.add(buttonsPanel, BorderLayout.SOUTH);

            this.containerPanel.add(card, BorderLayout.CENTER);
        }
        private void clearForm() {
            txtStudentName.setText("");
            txtStudentId.setText("");
            txtContactInfo.setText("");
            txtItemName.setText("");
            cmbCategory.setSelectedIndex(0);
            txtLocation.setText("");
            txtDate.setText("");
            txtDescription.setText("");
        }
        private void handleSubmit() {
            String studentName = txtStudentName.getText().trim();
            String studentId = txtStudentId.getText().trim();
            String contactInfo = txtContactInfo.getText().trim();
            String itemName = txtItemName.getText().trim();
            String category = (String) cmbCategory.getSelectedItem();
            String location = txtLocation.getText().trim();
            String date = txtDate.getText().trim();
            String description = txtDescription.getText().trim();

            String validationError = ReportManager.validateReportFields(
                    studentName,
                    studentId,
                    itemName,
                    category,
                    description,
                    location,
                    date
            );

            if (validationError != null) {
                JOptionPane.showMessageDialog(
                        CampusLostFoundGUI.this,
                        validationError,
                        "Invalid Input",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String reportId;
            ItemReport report;

            if (isLostForm) {
                reportId = reportManager.generateUniqueReportId("LOST");

                report = new LostItem(
                        reportId,
                        studentName,
                        studentId,
                        contactInfo,
                        itemName,
                        category,
                        description,
                        location,
                        date
                );
            } else {
                reportId = reportManager.generateUniqueReportId("FOUND");

                report = new FoundItem(
                        reportId,
                        studentName,
                        studentId,
                        contactInfo,
                        itemName,
                        category,
                        description,
                        location,
                        date
                );
            }

            if (reportManager.addReport(report)) {
                JOptionPane.showMessageDialog(
                        CampusLostFoundGUI.this,
                        "Report submitted successfully!\n\n"
                                + "Report ID: " + reportId
                                + "\nType: " + report.getTypeLabel(),
                        "Report Submitted",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
            } else {
                String error = reportManager.getLastErrorMessage();

                if (error == null || error.isEmpty()) {
                    error = "Failed to submit the report.";
                }

                JOptionPane.showMessageDialog(
                        CampusLostFoundGUI.this,
                        error,
                        "Submission Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}

