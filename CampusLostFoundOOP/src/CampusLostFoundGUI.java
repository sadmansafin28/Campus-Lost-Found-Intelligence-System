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
}
