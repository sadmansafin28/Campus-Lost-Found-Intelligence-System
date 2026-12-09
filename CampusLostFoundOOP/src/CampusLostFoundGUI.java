package campuslostfound;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Main Java Swing graphical interface for the Campus Lost and Found Intelligent System.
 *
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
}

