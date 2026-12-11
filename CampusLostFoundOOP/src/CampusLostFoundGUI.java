package campuslostfound;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Main Java Swing graphical interface for the Campus Lost and Found Intelligent System.
 *
 * Features role-based access (StudentUser vs StaffUser), Submit Lost/Found reports,
 * Browse & CSV Export, Intelligent Rule-Based Matcher, Ownership Claims Desk,
 * Dashboard Category Analytics, and System Activity Audit Log.
 */
public class CampusLostFoundGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String[] REPORT_TABLE_COLUMNS = {
        "Report ID", "Report Type", "Item Name", "Category", "Location", "Date", "Status"
    };

    private static final String[] MATCH_TABLE_COLUMNS = {
        "Match %", "Lost ID", "Lost Item", "Found ID", "Found Item", "Category", "Score Breakdown"
    };

    private static final String[] CLAIM_TABLE_COLUMNS = {
        "Claim ID", "Report ID", "Item Name", "Type", "Claimant", "University ID", "Submitted", "Status"
    };

    private static final String[] ACTIVITY_TABLE_COLUMNS = {
        "Timestamp", "Actor", "Role", "Action", "Details"
    };

    private static final String[] RECENT_FEED_COLUMNS = {
        "Time", "Actor", "Action", "Summary"
    };

    // Core backend managers & authenticated session
    private final ReportManager reportManager;
    private final MatchEngine matchEngine;
    private final AuthManager authManager;
    private final ClaimManager claimManager;
    private final ActivityLogger activityLogger;
    private final NotificationManager notificationManager;
    private final UserAccount currentUser;

    // Navigation & header controls
    private JTabbedPane tabbedPane;
    private JButton[] navButtons;

    // Hover-to-reveal sidebar state
    private static final int SIDEBAR_WIDTH = 224;
    private static final int SIDEBAR_STRIP_WIDTH = 12;
    private JPanel headerPanelRef;
    private JPanel sidebarPanelRef;
    private JPanel sidebarStrip;
    private javax.swing.Timer sidebarTimer;
    private int sidebarVisible = 0;
    private long sidebarLastInside = 0L;
    private JButton btnNotifications;
    private JButton btnMobileWeb;
    private WebPortalServer webPortalServer;

    // Dashboard components
    private JLabel lblTotalReports;
    private JLabel lblLostItems;
    private JLabel lblFoundItems;
    private JLabel lblResolvedReports;
    private JLabel lblPendingClaims;
    private CategoryChartPanel categoryChartPanel;
    private DefaultTableModel recentActivityModel;

    // Submission forms
    private ReportFormPanel lostFormPanel;
    private ReportFormPanel foundFormPanel;

    // Browse tab components & live inspector
    private DefaultTableModel browseTableModel;
    private JTable browseTable;
    private JLabel lblInspectorPhoto;
    private JLabel lblInspectorTitle;
    private JTextArea txtInspectorBody;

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

    // Claims Desk tab components
    private JComboBox<String> cmbClaimFilter;
    private DefaultTableModel claimTableModel;
    private JTable claimTable;
    private JLabel lblClaimStatus;
    private ArrayList<ClaimRequest> displayedClaims;

    // Activity Log tab components
    private JComboBox<String> cmbActivityFilter;
    private DefaultTableModel activityTableModel;
    private JTable activityTable;
    private JLabel lblActivityStatus;

    /**
     * Default constructor using standard storage files and a default Staff demo session.
     */
    public CampusLostFoundGUI() {
        this(new ReportManager());
    }

    /**
     * Backward-compatible constructor accepting an existing ReportManager instance.
     * Creates a default Staff session for direct launches and standalone tests.
     */
    public CampusLostFoundGUI(ReportManager reportManager) {
        this(
                reportManager,
                new AuthManager(),
                new ClaimManager(),
                new ActivityLogger(),
                new StaffUser(
                        "admin",
                        UserAccount.hashPassword("admin123"),
                        "Dr. Mahmud Hasan",
                        "STAFF-001",
                        "lostfound@university.edu",
                        "Student Affairs",
                        "Lost & Found Coordinator"
                )
        );
    }

    /**
     * Backward-compatible 5-argument constructor.
     */
    public CampusLostFoundGUI(ReportManager reportManager, AuthManager authManager,
                              ClaimManager claimManager, ActivityLogger activityLogger,
                              UserAccount currentUser) {
        this(reportManager, authManager, claimManager, activityLogger,
                new NotificationManager(), currentUser);
    }

    /**
     * Full authenticated constructor launched after LoginFrame authentication.
     */
    public CampusLostFoundGUI(ReportManager reportManager, AuthManager authManager,
                              ClaimManager claimManager, ActivityLogger activityLogger,
                              NotificationManager notificationManager, UserAccount currentUser) {
        this.reportManager = reportManager != null ? reportManager : new ReportManager();
        this.authManager = authManager != null ? authManager : new AuthManager();
        this.claimManager = claimManager != null ? claimManager : new ClaimManager();
        this.activityLogger = activityLogger != null ? activityLogger : new ActivityLogger();
        this.notificationManager = notificationManager != null
                ? notificationManager
                : new NotificationManager();
        this.currentUser = currentUser != null ? currentUser : new StaffUser(
                "admin", UserAccount.hashPassword("admin123"),
                "Campus Coordinator", "STAFF-001", "lostfound@university.edu",
                "Student Affairs", "Lost & Found Coordinator");
        this.matchEngine = new MatchEngine(this.reportManager);
        this.currentMatchResults = new ArrayList<MatchResult>();
        this.displayedClaims = new ArrayList<ClaimRequest>();

        initializeFrame();
        buildMainLayout();
        refreshAllViews();

        final String loadError = this.reportManager.getLastErrorMessage();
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
        ThemePalette.applyGlobalUiDefaults();
        setTitle("Campus Lost and Found Intelligent System - " + currentUser.getRoleDisplayName());
        setIconImages(ThemePalette.createAppIconImages());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemePalette.BG_LIGHT);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopWebPortalSilently();
            }
        });
    }

    private void buildMainLayout() {
        headerPanelRef = createHeaderPanel();
        add(headerPanelRef, BorderLayout.NORTH);

        // Sidebar is hidden by default: a thin strip stays at the left edge and
        // the full panel slides out over the content when the mouse touches it.
        sidebarPanelRef = createSidebarPanel();
        sidebarPanelRef.setVisible(false);
        getLayeredPane().add(sidebarPanelRef, javax.swing.JLayeredPane.PALETTE_LAYER);
        sidebarStrip = createSidebarHoverStrip();
        add(sidebarStrip, BorderLayout.WEST);
        initSidebarAnimation();

        tabbedPane = new JTabbedPane();
        ThemePalette.hideTabStrip(tabbedPane); // navigation is via the sidebar only

        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Submit Lost", createLostItemPanel());
        tabbedPane.addTab("Submit Found", createFoundItemPanel());
        tabbedPane.addTab("Browse Reports", createBrowseReportsPanel());
        tabbedPane.addTab("Search", createSearchPanel());
        tabbedPane.addTab("Matches", createMatchingPanel());
        tabbedPane.addTab("Claims Desk", createClaimsDeskPanel());
        tabbedPane.addTab("Activity Log", createActivityLogPanel());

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
        JPanel header = new JPanel(new BorderLayout(12, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ThemePalette.SIDEBAR_NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(ThemePalette.BORDER_LIGHT);
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel leftBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftBrand.setOpaque(false);

        JComponent emblem = ThemePalette.createLogoComponent(36);

        JPanel titleStack = new JPanel(new GridLayout(2, 1));
        titleStack.setOpaque(false);

        JLabel title = new JLabel("Campus Lost & Found");
        title.setFont(ThemePalette.FONT_TITLE);
        title.setForeground(ThemePalette.TEXT_DARK);

        JLabel subtitle = new JLabel("Intelligent Recovery System");
        subtitle.setFont(ThemePalette.FONT_SMALL);
        subtitle.setForeground(ThemePalette.TEXT_MUTED);

        titleStack.add(title);
        titleStack.add(subtitle);
        leftBrand.add(emblem);
        leftBrand.add(titleStack);

        // User session & account controls
        JPanel rightAccount = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        rightAccount.setOpaque(false);

        JPanel avatar = ThemePalette.createUserAvatarBadge(
                currentUser.getFullName(),
                currentUser.hasAdminPrivileges() ? ThemePalette.INDIGO_ACCENT : ThemePalette.PRIMARY_BLUE
        );

        JLabel userBadge = new JLabel("<html><b style='color:#F3F0FA'>" + currentUser.getFullName()
                + "</b><br><span style='color:#A196B8'>" + currentUser.getRoleLabel() + "</span></html>");
        userBadge.setFont(ThemePalette.FONT_SMALL);
        userBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, ThemePalette.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(0, 10, 0, 4)));

        btnMobileWeb = ThemePalette.createGhostButton("Mobile / Web");
        btnMobileWeb.setToolTipText("Start or open the responsive Mobile & PC Web App");
        btnMobileWeb.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleMobileWebPortalDialog();
            }
        });

        btnNotifications = ThemePalette.createGhostButton("Alerts (0)");
        btnNotifications.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleNotificationsDialog();
            }
        });

        JButton btnProfile = ThemePalette.createGhostButton("My Profile");
        btnProfile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleShowProfileDialog();
            }
        });

        JButton btnLogout = ThemePalette.createGhostButton("Log out");
        btnLogout.setForeground(ThemePalette.DANGER_RED);
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });

        rightAccount.add(btnMobileWeb);
        rightAccount.add(btnNotifications);
        if (currentUser.hasAdminPrivileges()) {
            JButton btnUsers = ThemePalette.createGhostButton("Users");
            btnUsers.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleUsersDirectoryDialog();
                }
            });
            rightAccount.add(btnUsers);
        }
        rightAccount.add(btnProfile);
        rightAccount.add(btnLogout);
        rightAccount.add(userBadge);
        rightAccount.add(avatar);

        header.add(leftBrand, BorderLayout.WEST);
        header.add(rightAccount, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ThemePalette.SIDEBAR_NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        JPanel navContainer = new JPanel(new GridLayout(9, 1, 0, 6));
        navContainer.setOpaque(false);

        JLabel menuHeader = new JLabel("MENU");
        menuHeader.setFont(new Font(ThemePalette.UI_FONT_FAMILY, Font.BOLD, 11));
        menuHeader.setForeground(ThemePalette.SIDEBAR_CAPTION);
        menuHeader.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 0));
        navContainer.add(menuHeader);

        String[] labels = {
            "Dashboard",
            "Submit Lost Item",
            "Submit Found Item",
            "Browse All Reports",
            "Search Reports",
            "Intelligent Matcher",
            "Claims Desk",
            "Activity Log"
        };

        navButtons = new JButton[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int tabIndex = i;
            JButton btn = createSidebarButton(labels[i], tabIndex);
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    switchToTab(tabIndex);
                }
            });
            navButtons[i] = btn;
            navContainer.add(btn);
        }

        JButton btnSettings = createSidebarSettingsButton();
        btnSettings.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSettingsDialog();
            }
        });
        JPanel settingsHolder = new JPanel(new BorderLayout());
        settingsHolder.setOpaque(false);
        settingsHolder.add(btnSettings, BorderLayout.CENTER);

        sidebar.add(navContainer, BorderLayout.NORTH);
        sidebar.add(settingsHolder, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createSidebarHoverStrip() {
        JPanel strip = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemePalette.SIDEBAR_NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(ThemePalette.SIDEBAR_ACTIVE);
                g2.fillRect(getWidth() - 2, 0, 2, getHeight());
                // small grip handle in the middle hinting that the menu can be revealed
                g2.setColor(ThemePalette.SIDEBAR_CAPTION);
                int cy = getHeight() / 2;
                for (int i = -1; i <= 1; i++) {
                    g2.fillOval(getWidth() / 2 - 3, cy + i * 8 - 1, 3, 3);
                }
                g2.dispose();
            }
        };
        strip.setOpaque(false);
        strip.setPreferredSize(new Dimension(SIDEBAR_STRIP_WIDTH, 0));
        strip.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        strip.setToolTipText("Hover to open menu");
        strip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sidebarLastInside = System.currentTimeMillis();
                if (sidebarTimer != null && !sidebarTimer.isRunning()) {
                    sidebarTimer.start();
                }
            }
        });
        return strip;
    }

    private void initSidebarAnimation() {
        sidebarTimer = new javax.swing.Timer(15, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                java.awt.PointerInfo info = java.awt.MouseInfo.getPointerInfo();
                boolean inside = false;
                if (info != null && isShowing()) {
                    java.awt.Point mp = info.getLocation();
                    javax.swing.SwingUtilities.convertPointFromScreen(mp, getLayeredPane());
                    java.awt.Rectangle zone = sidebarVisible > 0
                            ? sidebarPanelRef.getBounds()
                            : javax.swing.SwingUtilities.convertRectangle(
                                    sidebarStrip.getParent(), sidebarStrip.getBounds(), getLayeredPane());
                    inside = zone.contains(mp);
                }
                long now = System.currentTimeMillis();
                if (inside) {
                    sidebarLastInside = now;
                }
                // Short grace delay before closing so it doesn't flicker at the edge
                boolean wantOpen = inside || (sidebarVisible > 0 && now - sidebarLastInside < 250);
                int target = wantOpen ? SIDEBAR_WIDTH : 0;
                if (sidebarVisible != target) {
                    int step = Math.max(8, Math.abs(target - sidebarVisible) / 3);
                    sidebarVisible = target > sidebarVisible
                            ? Math.min(target, sidebarVisible + step)
                            : Math.max(target, sidebarVisible - step);
                    layoutSidebarOverlay();
                } else if (target == 0) {
                    sidebarTimer.stop();
                }
            }
        });
        getLayeredPane().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                layoutSidebarOverlay();
            }
        });
    }

    private void layoutSidebarOverlay() {
        if (sidebarPanelRef == null || headerPanelRef == null) {
            return;
        }
        java.awt.Point origin = javax.swing.SwingUtilities.convertPoint(
                headerPanelRef, 0, headerPanelRef.getHeight(), getLayeredPane());
        int height = Math.max(0, getLayeredPane().getHeight() - origin.y);
        sidebarPanelRef.setBounds(sidebarVisible - SIDEBAR_WIDTH, origin.y, SIDEBAR_WIDTH, height);
        sidebarPanelRef.setVisible(sidebarVisible > 0);
        getLayeredPane().repaint();
    }

    /** Draws a small line icon (about 16px) for a sidebar menu item, centred on (cx, cy). */
    private static void drawNavIcon(Graphics2D g2, int index, int cx, int cy, Color color) {
        java.awt.Stroke oldStroke = g2.getStroke();
        g2.setColor(color);
        g2.setStroke(new java.awt.BasicStroke(1.7f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        switch (index) {
            case 0: // Dashboard: 2x2 grid
                g2.drawRoundRect(cx - 7, cy - 7, 6, 6, 2, 2);
                g2.drawRoundRect(cx + 1, cy - 7, 6, 6, 2, 2);
                g2.drawRoundRect(cx - 7, cy + 1, 6, 6, 2, 2);
                g2.drawRoundRect(cx + 1, cy + 1, 6, 6, 2, 2);
                break;
            case 1: // Submit Lost: circle with "!"
                g2.drawOval(cx - 8, cy - 8, 16, 16);
                g2.drawLine(cx, cy - 4, cx, cy + 1);
                g2.fillOval(cx - 1, cy + 3, 2, 2);
                break;
            case 2: // Submit Found: circle with check
                g2.drawOval(cx - 8, cy - 8, 16, 16);
                g2.drawPolyline(new int[] {cx - 4, cx - 1, cx + 4}, new int[] {cy, cy + 3, cy - 3}, 3);
                break;
            case 3: // Browse: list
                for (int i = -1; i <= 1; i++) {
                    g2.fillOval(cx - 8, cy + i * 5 - 1, 3, 3);
                    g2.drawLine(cx - 3, cy + i * 5, cx + 8, cy + i * 5);
                }
                break;
            case 4: // Search: magnifier
                g2.drawOval(cx - 7, cy - 7, 11, 11);
                g2.drawLine(cx + 2, cy + 2, cx + 8, cy + 8);
                break;
            case 5: // Intelligent Matcher: two overlapping circles
                g2.drawOval(cx - 9, cy - 5, 10, 10);
                g2.drawOval(cx - 1, cy - 5, 10, 10);
                break;
            case 6: // Claims Desk: document with lines
                g2.drawRoundRect(cx - 6, cy - 8, 12, 16, 3, 3);
                g2.drawLine(cx - 3, cy - 3, cx + 3, cy - 3);
                g2.drawLine(cx - 3, cy + 1, cx + 3, cy + 1);
                g2.drawLine(cx - 3, cy + 5, cx + 1, cy + 5);
                break;
            case 7: // Activity Log: clock
                g2.drawOval(cx - 8, cy - 8, 16, 16);
                g2.drawLine(cx, cy - 4, cx, cy);
                g2.drawLine(cx, cy, cx + 3, cy + 2);
                break;
            default:
                g2.fillOval(cx - 3, cy - 3, 6, 6);
                break;
        }
        g2.setStroke(oldStroke);
    }

    /** Bottom-of-sidebar "Settings" button with a hand-drawn gear icon. */
    private JButton createSidebarSettingsButton() {
        final JButton button = new JButton("Settings") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(70, 48, 110));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                // gear icon
                int cx = 24;
                int cy = getHeight() / 2;
                g2.setColor(ThemePalette.INDIGO_ACCENT);
                g2.setStroke(new java.awt.BasicStroke(2.2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 8; i++) {
                    double ang = Math.PI / 4 * i;
                    g2.drawLine((int) Math.round(cx + Math.cos(ang) * 6.5), (int) Math.round(cy + Math.sin(ang) * 6.5),
                            (int) Math.round(cx + Math.cos(ang) * 9), (int) Math.round(cy + Math.sin(ang) * 9));
                }
                g2.drawOval(cx - 6, cy - 6, 12, 12);
                g2.fillOval(cx - 2, cy - 2, 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(ThemePalette.FONT_LABEL);
        button.setForeground(Color.WHITE);
        button.setBackground(ThemePalette.SIDEBAR_HOVER);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 44, 12, 12));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setToolTipText("Account, security and app settings");
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ThemePalette.SIDEBAR_ACTIVE_BG);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ThemePalette.SIDEBAR_HOVER);
            }
        });
        return button;
    }

    private JPanel createSettingsRow(String title, String description, JButton action) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(ThemePalette.SUBTLE_SURFACE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemePalette.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 14, 10, 12)));
        JLabel text = new JLabel("<html><b style='color:#F3F0FA;'>" + title + "</b><br>"
                + "<span style='color:#A196B8;'>" + description + "</span></html>");
        text.setFont(ThemePalette.FONT_BODY);
        row.add(text, BorderLayout.CENTER);
        row.add(action, BorderLayout.EAST);
        row.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 4));
        return row;
    }

    private JLabel createSettingsSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(ThemePalette.UI_FONT_FAMILY, Font.BOLD, 11));
        label.setForeground(ThemePalette.SIDEBAR_CAPTION);
        label.setBorder(BorderFactory.createEmptyBorder(14, 2, 6, 0));
        label.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        return label;
    }

    private void handleSettingsDialog() {
        final JDialog dialog = new JDialog(this, "Settings", true);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemePalette.CARD_WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Header: who is signed in
        JLabel who = new JLabel("<html><span style='font-size:15px;color:#F3F0FA;'><b>Settings</b></span><br>"
                + "<span style='color:#A196B8;'>Signed in as </span>"
                + "<b style='color:#FFFFFF;'>" + currentUser.getFullName() + "</b>"
                + "<span style='color:#B7A5DA;'> &middot; " + currentUser.getRoleDisplayName() + "</span></html>");
        who.setFont(ThemePalette.FONT_BODY);
        root.add(who, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new javax.swing.BoxLayout(list, javax.swing.BoxLayout.Y_AXIS));

        // Account & security
        list.add(createSettingsSectionLabel("ACCOUNT & SECURITY"));
        JButton btnPwd = ThemePalette.createActionButton("Change", ThemePalette.PRIMARY_BLUE);
        btnPwd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleChangePasswordDialog();
            }
        });
        list.add(createSettingsRow("Change password", "Update the password used to sign in.", btnPwd));
        list.add(javax.swing.Box.createVerticalStrut(8));
        JButton btnProfile = ThemePalette.createGhostButton("Open");
        btnProfile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleShowProfileDialog();
            }
        });
        list.add(createSettingsRow("My profile", "View your account details and permissions.", btnProfile));

        // Notifications
        list.add(createSettingsSectionLabel("NOTIFICATIONS"));
        JButton btnAlerts = ThemePalette.createGhostButton("Open");
        btnAlerts.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleNotificationsDialog();
            }
        });
        list.add(createSettingsRow("Alerts & match notifications", "Review your match and claim alerts.", btnAlerts));
        list.add(javax.swing.Box.createVerticalStrut(8));
        JButton btnReadAll = ThemePalette.createGhostButton("Mark read");
        btnReadAll.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                notificationManager.markAllAsRead(currentUser);
                refreshNotificationBadge();
                JOptionPane.showMessageDialog(dialog, "All notifications marked as read.",
                        "Notifications", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        list.add(createSettingsRow("Mark all as read", "Clear the unread badge in one click.", btnReadAll));

        // App
        list.add(createSettingsSectionLabel("APP"));
        JButton btnWeb = ThemePalette.createGhostButton("Open");
        btnWeb.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleMobileWebPortalDialog();
            }
        });
        list.add(createSettingsRow("Mobile / Web app", "Start or open the phone &amp; browser version.", btnWeb));
        if (currentUser.hasAdminPrivileges()) {
            list.add(javax.swing.Box.createVerticalStrut(8));
            JButton btnUsers = ThemePalette.createGhostButton("Open");
            btnUsers.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleUsersDirectoryDialog();
                }
            });
            list.add(createSettingsRow("User directory", "Browse registered accounts (admin only).", btnUsers));
        }

        // Session
        list.add(createSettingsSectionLabel("SESSION"));
        JButton btnLogout = ThemePalette.createGhostButton("Log out");
        btnLogout.setForeground(ThemePalette.DANGER_RED);
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                handleLogout();
            }
        });
        list.add(createSettingsRow("Sign out", "End this session and return to the login screen.", btnLogout));

        JScrollPane scroll = ThemePalette.createModernScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        JButton btnClose = ThemePalette.createActionButton("Close", ThemePalette.PRIMARY_BLUE);
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        footer.add(btnClose);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        }, javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setSize(520, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JButton createSidebarButton(String text, final int tabIndex) {
        final JButton button = new JButton(text) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = tabbedPane != null && tabbedPane.getSelectedIndex() == tabIndex;
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (active) {
                    g2.setColor(ThemePalette.BRAND_TEAL);
                    g2.fillRoundRect(0, 8, 3, getHeight() - 16, 3, 3);
                }
                Color iconColor = active ? ThemePalette.INDIGO_ACCENT : ThemePalette.SIDEBAR_CAPTION;
                if (getModel().isRollover() && !active) {
                    iconColor = ThemePalette.SIDEBAR_TEXT;
                }
                drawNavIcon(g2, tabIndex, 26, getHeight() / 2, iconColor);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(ThemePalette.FONT_BODY);
        button.setForeground(ThemePalette.SIDEBAR_TEXT);
        button.setBackground(ThemePalette.SIDEBAR_NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 46, 9, 12));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (tabbedPane != null && tabbedPane.getSelectedIndex() != tabIndex) {
                    button.setBackground(ThemePalette.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (tabbedPane != null && tabbedPane.getSelectedIndex() != tabIndex) {
                    button.setBackground(ThemePalette.SIDEBAR_NAVY);
                }
            }
        });
        return button;
    }

    private void updateSidebarHighlight(int activeIndex) {
        if (navButtons == null) {
            return;
        }
        for (int i = 0; i < navButtons.length; i++) {
            if (i == activeIndex) {
                navButtons[i].setBackground(ThemePalette.SIDEBAR_ACTIVE_BG);
                navButtons[i].setForeground(Color.WHITE);
                navButtons[i].setFont(ThemePalette.FONT_LABEL);
            } else {
                navButtons[i].setBackground(ThemePalette.SIDEBAR_NAVY);
                navButtons[i].setForeground(ThemePalette.SIDEBAR_TEXT);
                navButtons[i].setFont(ThemePalette.FONT_BODY);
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

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(ThemePalette.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Welcome banner
        JPanel welcomeCard = ThemePalette.createWhiteCardPanel(new BorderLayout(8, 6));
        JLabel welcomeTitle = new JLabel(
                "Welcome back, " + currentUser.getFullName() + " (" + currentUser.getRoleDisplayName() + ")");
        welcomeTitle.setFont(ThemePalette.FONT_SECTION);
        welcomeTitle.setForeground(ThemePalette.TEXT_DARK);

        String roleTip = currentUser.hasAdminPrivileges()
                ? "Coordinator Access: You can verify & approve claims, resolve any matched report, export CSV, and manage audit logs."
                : "Student Access: Report lost or found items, run smart matches, submit ownership claims, and track your own reports.";
        JLabel welcomeDesc = new JLabel("<html>" + roleTip + "</html>");
        welcomeDesc.setFont(ThemePalette.FONT_BODY);
        welcomeDesc.setForeground(ThemePalette.TEXT_MUTED);

        welcomeCard.add(welcomeTitle, BorderLayout.NORTH);
        welcomeCard.add(welcomeDesc, BorderLayout.CENTER);

        // Summary statistics cards (5 columns)
        JPanel statsGrid = new JPanel(new GridLayout(1, 5, 12, 12));
        statsGrid.setBackground(ThemePalette.BG_LIGHT);

        lblTotalReports = new JLabel("0");
        lblLostItems = new JLabel("0");
        lblFoundItems = new JLabel("0");
        lblResolvedReports = new JLabel("0");
        lblPendingClaims = new JLabel("0");

        statsGrid.add(createStatCard("Total Reports", lblTotalReports, ThemePalette.PRIMARY_BLUE));
        statsGrid.add(createStatCard("Lost Items", lblLostItems, ThemePalette.WARNING_AMBER));
        statsGrid.add(createStatCard("Found Items", lblFoundItems, ThemePalette.SUCCESS_GREEN));
        statsGrid.add(createStatCard("Resolved Reports", lblResolvedReports, ThemePalette.SECONDARY_SLATE));
        statsGrid.add(createStatCard("Pending Claims", lblPendingClaims, ThemePalette.INDIGO_ACCENT));

        // Quick Actions Card
        JPanel quickActionsCard = ThemePalette.createWhiteCardPanel(new BorderLayout(8, 8));
        JLabel actionsTitle = new JLabel("Quick Actions");
        actionsTitle.setFont(ThemePalette.FONT_SECTION);
        actionsTitle.setForeground(ThemePalette.TEXT_DARK);

        JPanel actionButtons = new JPanel(new WrapRowLayout(10, 8, true));
        actionButtons.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        actionButtons.setBackground(ThemePalette.CARD_WHITE);

        JButton btnQuickLost = ThemePalette.createActionButton("Report Lost Item", ThemePalette.PRIMARY_BLUE);
        btnQuickLost.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchToTab(1);
            }
        });

        JButton btnQuickFound = ThemePalette.createActionButton("Report Found Item", ThemePalette.PRIMARY_BLUE);
        btnQuickFound.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchToTab(2);
            }
        });

        JButton btnQuickBrowse = ThemePalette.createActionButton("Browse All Reports", ThemePalette.SECONDARY_SLATE);
        btnQuickBrowse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchToTab(3);
            }
        });

        JButton btnQuickScan = ThemePalette.createActionButton("Scan All Matches", ThemePalette.SECONDARY_SLATE);
        btnQuickScan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runAllMatchesScan();
                switchToTab(5);
            }
        });

        JButton btnQuickClaims = ThemePalette.createActionButton("Open Claims Desk", ThemePalette.INDIGO_ACCENT);
        btnQuickClaims.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switchToTab(6);
            }
        });

        JButton btnLoadDemo = ThemePalette.createActionButton("Load Sample Demo Data", ThemePalette.WARNING_AMBER);
        btnLoadDemo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLoadSampleData();
            }
        });

        actionButtons.add(btnQuickLost);
        actionButtons.add(btnQuickFound);
        actionButtons.add(btnQuickBrowse);
        actionButtons.add(btnQuickScan);
        actionButtons.add(btnQuickClaims);
        actionButtons.add(btnLoadDemo);

        quickActionsCard.add(actionsTitle, BorderLayout.NORTH);
        quickActionsCard.add(actionButtons, BorderLayout.CENTER);

        // Analytics + Recent Campus Activity split
        JPanel analyticsSplit = new JPanel(new GridLayout(1, 2, 14, 14));
        analyticsSplit.setBackground(ThemePalette.BG_LIGHT);

        JPanel chartCard = ThemePalette.createWhiteCardPanel(new BorderLayout(8, 8));
        JLabel chartTitle = new JLabel("Reports by Category (Lost vs Found)");
        chartTitle.setFont(ThemePalette.FONT_SECTION);
        chartTitle.setForeground(ThemePalette.TEXT_DARK);
        categoryChartPanel = new CategoryChartPanel();
        JLabel matcherHint = new JLabel(
                "<html><b>Smart Match Formula:</b> Category (35) + Name (40) + Description (15) + Location (10) &ge; 50%</html>");
        matcherHint.setFont(ThemePalette.FONT_SMALL);
        matcherHint.setForeground(ThemePalette.TEXT_MUTED);
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(categoryChartPanel, BorderLayout.CENTER);
        chartCard.add(matcherHint, BorderLayout.SOUTH);

        JPanel feedCard = ThemePalette.createWhiteCardPanel(new BorderLayout(8, 8));
        JLabel feedTitle = new JLabel("Recent Campus Activity");
        feedTitle.setFont(ThemePalette.FONT_SECTION);
        feedTitle.setForeground(ThemePalette.TEXT_DARK);

        recentActivityModel = ThemePalette.createReadOnlyTableModel(RECENT_FEED_COLUMNS);
        JTable recentTable = ThemePalette.createStyledTable(recentActivityModel);
        recentTable.setRowHeight(28);
        JScrollPane feedScroll = ThemePalette.createModernScrollPane(recentTable);

        feedCard.add(feedTitle, BorderLayout.NORTH);
        feedCard.add(feedScroll, BorderLayout.CENTER);

        analyticsSplit.add(chartCard);
        analyticsSplit.add(feedCard);

        JPanel topGroup = new JPanel(new BorderLayout(12, 12));
        topGroup.setBackground(ThemePalette.BG_LIGHT);
        topGroup.add(welcomeCard, BorderLayout.NORTH);
        topGroup.add(statsGrid, BorderLayout.CENTER);
        topGroup.add(quickActionsCard, BorderLayout.SOUTH);

        panel.add(topGroup, BorderLayout.NORTH);
        panel.add(analyticsSplit, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, final Color accentColor) {
        JPanel card = ThemePalette.createRoundedCardPanel(new BorderLayout(8, 4), 14,
                ThemePalette.CARD_WHITE, ThemePalette.BORDER_LIGHT, 12, 14);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(new Font(ThemePalette.UI_FONT_FAMILY, Font.BOLD, 11));
        lblTitle.setForeground(ThemePalette.TEXT_MUTED);

        final long phaseOffset = Math.abs((long) title.hashCode() % 1800L);
        final JPanel badgeDot = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int r = accentColor.getRed();
                int gr = accentColor.getGreen();
                int b = accentColor.getBlue();

                // 0..1 loop, offset per card so the five dots don't pulse in sync
                double t = ((System.currentTimeMillis() + phaseOffset) % 2400L) / 2400.0;
                double breathe = Math.sin(t * 2 * Math.PI);

                // soft halo that breathes
                int haloAlpha = (int) (30 + 16 * breathe);
                g2.setColor(new Color(r, gr, b, haloAlpha));
                g2.fillOval(0, 0, 26, 26);

                // two ripple rings expanding outward and fading
                g2.setStroke(new java.awt.BasicStroke(1.6f));
                for (int k = 0; k < 2; k++) {
                    double rt = (t + k * 0.5) % 1.0;
                    double radius = 5.5 + 7.5 * rt;
                    int alpha = (int) (170 * (1.0 - rt) * (1.0 - rt));
                    g2.setColor(new Color(r, gr, b, Math.max(0, Math.min(255, alpha))));
                    g2.draw(new java.awt.geom.Ellipse2D.Double(13 - radius, 13 - radius, radius * 2, radius * 2));
                }

                // the dot itself, gently pulsing in size
                double dotR = 5.0 + 0.9 * breathe;
                g2.setColor(accentColor);
                g2.fill(new java.awt.geom.Ellipse2D.Double(13 - dotR, 13 - dotR, dotR * 2, dotR * 2));
                g2.dispose();
            }
        };
        // Animate only while the card is actually on screen.
        final javax.swing.Timer dotTimer = new javax.swing.Timer(40, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                badgeDot.repaint();
            }
        });
        badgeDot.addHierarchyListener(new java.awt.event.HierarchyListener() {
            @Override
            public void hierarchyChanged(java.awt.event.HierarchyEvent e) {
                if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (badgeDot.isShowing()) {
                        dotTimer.start();
                    } else {
                        dotTimer.stop();
                    }
                }
            }
        });
        badgeDot.setOpaque(false);
        badgeDot.setPreferredSize(new Dimension(28, 28));

        topRow.add(lblTitle, BorderLayout.WEST);
        topRow.add(badgeDot, BorderLayout.EAST);

        valueLabel.setFont(ThemePalette.FONT_STAT_VALUE);
        valueLabel.setForeground(ThemePalette.TEXT_DARK);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // =========================================================================
    // TAB 1 & TAB 2: SUBMIT LOST ITEM & SUBMIT FOUND ITEM
    // =========================================================================

    private JPanel createLostItemPanel() {
        lostFormPanel = new ReportFormPanel(
                "Submit Lost Item Report",
                "Last Seen Location *",
                "Date Lost (YYYY-MM-DD) *",
                "Owner Note for Finder (Optional)",
                "Submit Lost Report",
                true
        );
        return lostFormPanel.containerPanel;
    }

    private JPanel createFoundItemPanel() {
        foundFormPanel = new ReportFormPanel(
                "Submit Found Item Report",
                "Found Location *",
                "Date Found (YYYY-MM-DD) *",
                "Current Custody Location (Optional)",
                "Submit Found Report",
                false
        );
        return foundFormPanel.containerPanel;
    }

    /**
     * Reusable form panel shared by Lost Item and Found Item tabs.
     * Pre-fills reporter details from the logged-in UserAccount while supporting
     * manual edits, quick "Today" date insertion, and "Clear Form".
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
        private final JTextField txtExtraInfo;
        private final JTextArea txtDescription;
        private final JLabel lblPhotoStatus;
        private final boolean isLostForm;
        private File selectedPhotoFile;

        ReportFormPanel(String heading, String locationLabel, String dateLabel,
                        String extraLabel, String submitBtnLabel, boolean isLostForm) {
            this.isLostForm = isLostForm;
            this.selectedPhotoFile = null;
            this.containerPanel = new JPanel(new BorderLayout(12, 12));
            this.containerPanel.setBackground(ThemePalette.BG_LIGHT);
            this.containerPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(14, 14));

            JPanel headerPanel = new JPanel(new BorderLayout(2, 4));
            headerPanel.setBackground(ThemePalette.CARD_WHITE);
            JLabel lblHeading = new JLabel(heading);
            lblHeading.setFont(ThemePalette.FONT_SECTION);
            lblHeading.setForeground(ThemePalette.HEADER_NAVY);
            JLabel lblHint = new JLabel(
                    "Fields marked with * are required. Your signed-in profile can be filled anytime using 'Use My Profile'.");
            lblHint.setFont(ThemePalette.FONT_BODY);
            lblHint.setForeground(ThemePalette.TEXT_MUTED);
            headerPanel.add(lblHeading, BorderLayout.NORTH);
            headerPanel.add(lblHint, BorderLayout.SOUTH);

            JPanel fieldsPanel = new JPanel(new GridLayout(9, 2, 12, 8));
            fieldsPanel.setBackground(ThemePalette.CARD_WHITE);

            txtStudentName = ThemePalette.createInputField();
            txtStudentId = ThemePalette.createInputField();
            txtContactInfo = ThemePalette.createInputField();
            txtItemName = ThemePalette.createInputField();
            cmbCategory = new JComboBox<String>(ReportManager.ITEM_CATEGORIES);
            ThemePalette.styleComboBox(cmbCategory);
            txtLocation = ThemePalette.createInputField();
            txtDate = ThemePalette.createInputField();
            txtDate.setToolTipText("Enter date in YYYY-MM-DD format, e.g. 2026-12-07");
            txtExtraInfo = ThemePalette.createInputField();

            JPanel locationRow = new JPanel(new BorderLayout(8, 0));
            locationRow.setBackground(ThemePalette.CARD_WHITE);
            locationRow.add(txtLocation, BorderLayout.CENTER);
            final JButton btnPresets = ThemePalette.createOutlineButton("Presets", ThemePalette.SECONDARY_SLATE);
            btnPresets.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JPopupMenu menu = new JPopupMenu();
                    for (int i = 0; i < ReportManager.COMMON_CAMPUS_LOCATIONS.length; i++) {
                        final String loc = ReportManager.COMMON_CAMPUS_LOCATIONS[i];
                        JMenuItem item = new JMenuItem(loc);
                        item.setFont(ThemePalette.FONT_BODY);
                        item.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent evt) {
                                txtLocation.setText(loc);
                            }
                        });
                        menu.add(item);
                    }
                    menu.show(btnPresets, 0, btnPresets.getHeight());
                }
            });
            locationRow.add(btnPresets, BorderLayout.EAST);

            JPanel dateRow = new JPanel(new BorderLayout(8, 0));
            dateRow.setBackground(ThemePalette.CARD_WHITE);
            dateRow.add(txtDate, BorderLayout.CENTER);
            JButton btnToday = ThemePalette.createOutlineButton("Today", ThemePalette.PRIMARY_BLUE);
            btnToday.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    txtDate.setText(LocalDate.now().toString());
                }
            });
            dateRow.add(btnToday, BorderLayout.EAST);

            JPanel photoRow = new JPanel(new BorderLayout(8, 0));
            photoRow.setBackground(ThemePalette.CARD_WHITE);
            lblPhotoStatus = new JLabel("No photo selected");
            lblPhotoStatus.setFont(ThemePalette.FONT_SMALL);
            lblPhotoStatus.setForeground(ThemePalette.TEXT_MUTED);
            JPanel photoButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            photoButtons.setBackground(ThemePalette.CARD_WHITE);
            JButton btnAttachPhoto = ThemePalette.createOutlineButton("Attach Photo", ThemePalette.PRIMARY_BLUE);
            btnAttachPhoto.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    choosePhotoFile();
                }
            });
            JButton btnClearPhoto = ThemePalette.createOutlineButton("Clear Photo", ThemePalette.SECONDARY_SLATE);
            btnClearPhoto.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    selectedPhotoFile = null;
                    lblPhotoStatus.setText("No photo selected");
                }
            });
            photoButtons.add(btnAttachPhoto);
            photoButtons.add(btnClearPhoto);
            photoRow.add(lblPhotoStatus, BorderLayout.CENTER);
            photoRow.add(photoButtons, BorderLayout.EAST);

            fieldsPanel.add(ThemePalette.createFormLabel("Student Name *"));
            fieldsPanel.add(txtStudentName);
            fieldsPanel.add(ThemePalette.createFormLabel("Student ID *"));
            fieldsPanel.add(txtStudentId);
            fieldsPanel.add(ThemePalette.createFormLabel("Contact Information (Optional)"));
            fieldsPanel.add(txtContactInfo);
            fieldsPanel.add(ThemePalette.createFormLabel("Item Name *"));
            fieldsPanel.add(txtItemName);
            fieldsPanel.add(ThemePalette.createFormLabel("Category *"));
            fieldsPanel.add(cmbCategory);
            fieldsPanel.add(ThemePalette.createFormLabel(locationLabel));
            fieldsPanel.add(locationRow);
            fieldsPanel.add(ThemePalette.createFormLabel(dateLabel));
            fieldsPanel.add(dateRow);
            fieldsPanel.add(ThemePalette.createFormLabel(extraLabel));
            fieldsPanel.add(txtExtraInfo);
            fieldsPanel.add(ThemePalette.createFormLabel("Item Photo (Optional)"));
            fieldsPanel.add(photoRow);

            JPanel descPanel = new JPanel(new BorderLayout(8, 6));
            descPanel.setBackground(ThemePalette.CARD_WHITE);
            descPanel.add(ThemePalette.createFormLabel("Description * (Color, brand, distinguishing marks)"), BorderLayout.NORTH);

            txtDescription = new JTextArea(4, 30);
            txtDescription.setFont(ThemePalette.FONT_BODY);
            txtDescription.setLineWrap(true);
            txtDescription.setWrapStyleWord(true);
            txtDescription.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            JScrollPane descScroll = ThemePalette.createModernScrollPane(txtDescription);
            descPanel.add(descScroll, BorderLayout.CENTER);

            JPanel formCenter = new JPanel(new BorderLayout(12, 12));
            formCenter.setBackground(ThemePalette.CARD_WHITE);
            formCenter.add(fieldsPanel, BorderLayout.NORTH);
            formCenter.add(descPanel, BorderLayout.CENTER);

            JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttonsPanel.setBackground(ThemePalette.CARD_WHITE);

            JButton btnUseProfile = ThemePalette.createOutlineButton("Use My Profile", ThemePalette.INDIGO_ACCENT);
            btnUseProfile.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    applyLoggedInProfile();
                }
            });

            JButton btnClear = ThemePalette.createActionButton("Clear Form", ThemePalette.SECONDARY_SLATE);
            btnClear.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    clearForm();
                }
            });

            JButton btnSubmit = ThemePalette.createActionButton(submitBtnLabel, ThemePalette.PRIMARY_BLUE);
            btnSubmit.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleSubmit();
                }
            });

            buttonsPanel.add(btnUseProfile);
            buttonsPanel.add(btnClear);
            buttonsPanel.add(btnSubmit);

            card.add(headerPanel, BorderLayout.NORTH);
            card.add(formCenter, BorderLayout.CENTER);
            card.add(buttonsPanel, BorderLayout.SOUTH);

            this.containerPanel.add(card, BorderLayout.CENTER);
            applyLoggedInProfile();
        }

        private void choosePhotoFile() {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Item Photo");
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Image Files (*.png, *.jpg, *.jpeg, *.gif)", "png", "jpg", "jpeg", "gif"));
            if (chooser.showOpenDialog(CampusLostFoundGUI.this) == JFileChooser.APPROVE_OPTION) {
                selectedPhotoFile = chooser.getSelectedFile();
                lblPhotoStatus.setText(selectedPhotoFile.getName());
            }
        }

        private void applyLoggedInProfile() {
            if (currentUser != null) {
                txtStudentName.setText(currentUser.getFullName());
                txtStudentId.setText(currentUser.getUniversityId());
                txtContactInfo.setText(currentUser.getEmail());
            }
        }

        private void handleSubmit() {
            String studentName = txtStudentName.getText();
            String studentId = txtStudentId.getText();
            String contactInfo = txtContactInfo.getText();
            String itemName = txtItemName.getText();
            String category = (String) cmbCategory.getSelectedItem();
            String location = txtLocation.getText();
            String dateText = txtDate.getText();
            String extraInfo = txtExtraInfo.getText();
            String description = txtDescription.getText();

            try {
                ReportManager.validateReportFieldsChecked(
                        studentName, studentId, itemName, category, description, location, dateText
                );

                String prefix = isLostForm ? "LOST" : "FOUND";
                String reportId = reportManager.generateUniqueReportId(prefix);

                // Runtime Polymorphism: parent reference ItemReport stores LostItem or FoundItem
                ItemReport newReport;
                if (isLostForm) {
                    newReport = new LostItem(reportId, studentName, studentId, contactInfo,
                            itemName, category, description, location, dateText,
                            ItemReport.STATUS_ACTIVE, extraInfo);
                } else {
                    newReport = new FoundItem(reportId, studentName, studentId, contactInfo,
                            itemName, category, description, location, dateText,
                            ItemReport.STATUS_ACTIVE, extraInfo);
                }

                if (selectedPhotoFile != null) {
                    String savedPhoto = ItemImageHelper.copyPhotoForReportChecked(selectedPhotoFile, reportId, null);
                    newReport.setImagePath(savedPhoto);
                }

                reportManager.addReportChecked(newReport);
                activityLogger.log(
                        currentUser,
                        isLostForm ? "SUBMIT_LOST" : "SUBMIT_FOUND",
                        "Submitted " + reportId + " (" + newReport.getItemName() + " at " + newReport.getLocation() + ")"
                );
                ArrayList<MatchResult> autoMatches = matchEngine.findMatches(newReport, reportManager.getAllReports());
                notificationManager.notifyMatchCandidates(newReport, autoMatches, authManager);

                clearForm();
                refreshAllViews();
                String matchNote = autoMatches.isEmpty()
                        ? ""
                        : "\nInstant Match Alert: " + autoMatches.size()
                          + " potential match(es) detected (>= 50%)!";
                JOptionPane.showMessageDialog(
                        CampusLostFoundGUI.this,
                        newReport.getTypeLabel() + " item report submitted successfully!\nReport ID: "
                        + reportId + matchNote,
                        "Report Submitted",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DuplicateRecordException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }

        private void clearForm() {
            txtStudentName.setText("");
            txtStudentId.setText("");
            txtContactInfo.setText("");
            txtItemName.setText("");
            cmbCategory.setSelectedIndex(0);
            txtLocation.setText("");
            txtDate.setText("");
            txtExtraInfo.setText("");
            txtDescription.setText("");
            selectedPhotoFile = null;
            lblPhotoStatus.setText("No photo selected");
        }
    }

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

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionBar.setBackground(ThemePalette.CARD_WHITE);

        JButton btnRefresh = ThemePalette.createActionButton("Refresh", ThemePalette.SECONDARY_SLATE);
        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAllViews();
            }
        });

        JButton btnExportCsv = ThemePalette.createOutlineButton("Export CSV", ThemePalette.PRIMARY_BLUE);
        btnExportCsv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleExportCsv(reportManager.getAllReports());
            }
        });

        JButton btnViewDetails = ThemePalette.createActionButton("View Details", ThemePalette.PRIMARY_BLUE);
        btnViewDetails.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleViewDetails(browseTable, browseTableModel);
            }
        });

        JButton btnEditReport = ThemePalette.createOutlineButton("Edit Report", ThemePalette.INDIGO_ACCENT);
        btnEditReport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleEditReport(browseTable, browseTableModel);
            }
        });

        JButton btnSubmitClaim = ThemePalette.createActionButton("Submit Claim", ThemePalette.INDIGO_ACCENT);
        btnSubmitClaim.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSubmitClaim(browseTable, browseTableModel);
            }
        });

        JButton btnMarkResolved = ThemePalette.createActionButton("Mark as Resolved", ThemePalette.SUCCESS_GREEN);
        btnMarkResolved.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleMarkResolved(browseTable, browseTableModel);
            }
        });

        JButton btnDeleteReport = ThemePalette.createActionButton("Delete Report", ThemePalette.DANGER_RED);
        btnDeleteReport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDeleteReport(browseTable, browseTableModel);
            }
        });

        JButton btnFindMatches = ThemePalette.createActionButton("Find Matching Items", ThemePalette.WARNING_AMBER);
        btnFindMatches.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleFindMatches(browseTable, browseTableModel);
            }
        });

        actionBar.add(btnRefresh);
        actionBar.add(btnExportCsv);
        actionBar.add(btnViewDetails);
        actionBar.add(btnEditReport);
        actionBar.add(btnSubmitClaim);
        actionBar.add(btnMarkResolved);
        actionBar.add(btnDeleteReport);
        actionBar.add(btnFindMatches);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(splitPane, BorderLayout.CENTER);
        card.add(actionBar, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 4: SEARCH SYSTEM
    // =========================================================================

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(ThemePalette.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(12, 12));

        JPanel topControls = new JPanel(new BorderLayout(8, 8));
        topControls.setBackground(ThemePalette.CARD_WHITE);

        JLabel title = new JLabel("Search Lost & Found Reports");
        title.setFont(ThemePalette.FONT_SECTION);
        title.setForeground(ThemePalette.HEADER_NAVY);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBackground(ThemePalette.CARD_WHITE);

        txtSearchKeyword = ThemePalette.createInputField();
        txtSearchKeyword.setColumns(18);
        txtSearchKeyword.setToolTipText("Search by Item Name, Category, Description, Location, or Report ID");
        txtSearchKeyword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executeSearch(true);
            }
        });

        String[] filterOptions = {"All", "Lost", "Found", "Active", "Resolved", "My Reports"};
        cmbSearchFilter = new JComboBox<String>(filterOptions);
        ThemePalette.styleComboBox(cmbSearchFilter);

        String[] categoryOptions = new String[ReportManager.ITEM_CATEGORIES.length + 1];
        categoryOptions[0] = "All Categories";
        for (int i = 0; i < ReportManager.ITEM_CATEGORIES.length; i++) {
            categoryOptions[i + 1] = ReportManager.ITEM_CATEGORIES[i];
        }
        cmbSearchCategory = new JComboBox<String>(categoryOptions);
        ThemePalette.styleComboBox(cmbSearchCategory);

        JButton btnSearch = ThemePalette.createActionButton("Search", ThemePalette.PRIMARY_BLUE);
        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executeSearch(true);
            }
        });

        JButton btnReset = ThemePalette.createActionButton("Show All", ThemePalette.SECONDARY_SLATE);
        btnReset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtSearchKeyword.setText("");
                cmbSearchFilter.setSelectedIndex(0);
                cmbSearchCategory.setSelectedIndex(0);
                executeSearch(false);
            }
        });

        filterBar.add(ThemePalette.createFormLabel("Keyword:"));
        filterBar.add(txtSearchKeyword);
        filterBar.add(ThemePalette.createFormLabel("Filter:"));
        filterBar.add(cmbSearchFilter);
        filterBar.add(ThemePalette.createFormLabel("Category:"));
        filterBar.add(cmbSearchCategory);
        filterBar.add(btnSearch);
        filterBar.add(btnReset);

        topControls.add(title, BorderLayout.NORTH);
        topControls.add(filterBar, BorderLayout.CENTER);

        searchTableModel = ThemePalette.createReadOnlyTableModel(REPORT_TABLE_COLUMNS);
        searchTable = ThemePalette.createStyledTable(searchTableModel);
        searchTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && searchTable.getSelectedRow() >= 0) {
                    handleViewDetails(searchTable, searchTableModel);
                }
            }
        });
        JScrollPane tableScroll = ThemePalette.createModernScrollPane(searchTable);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(ThemePalette.CARD_WHITE);

        lblSearchStatus = new JLabel("Showing 0 report(s).");
        lblSearchStatus.setFont(ThemePalette.FONT_LABEL);
        lblSearchStatus.setForeground(ThemePalette.TEXT_MUTED);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionButtons.setBackground(ThemePalette.CARD_WHITE);

        JButton btnViewDetails = ThemePalette.createActionButton("View Details", ThemePalette.PRIMARY_BLUE);
        btnViewDetails.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleViewDetails(searchTable, searchTableModel);
            }
        });

        JButton btnSubmitClaim = ThemePalette.createActionButton("Submit Claim", ThemePalette.INDIGO_ACCENT);
        btnSubmitClaim.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSubmitClaim(searchTable, searchTableModel);
            }
        });

        JButton btnMarkResolved = ThemePalette.createActionButton("Mark as Resolved", ThemePalette.SUCCESS_GREEN);
        btnMarkResolved.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleMarkResolved(searchTable, searchTableModel);
            }
        });

        JButton btnFindMatches = ThemePalette.createActionButton("Find Matching Items", ThemePalette.WARNING_AMBER);
        btnFindMatches.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleFindMatches(searchTable, searchTableModel);
            }
        });

        actionButtons.add(btnViewDetails);
        actionButtons.add(btnSubmitClaim);
        actionButtons.add(btnMarkResolved);
        actionButtons.add(btnFindMatches);

        bottomBar.add(lblSearchStatus, BorderLayout.WEST);
        bottomBar.add(actionButtons, BorderLayout.EAST);

        card.add(topControls, BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 5: INTELLIGENT MATCHING SYSTEM
    // =========================================================================

    private JPanel createMatchingPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(ThemePalette.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(ThemePalette.CARD_WHITE);

        JLabel title = new JLabel("Intelligent Rule-Based Matching System");
        title.setFont(ThemePalette.FONT_SECTION);
        title.setForeground(ThemePalette.HEADER_NAVY);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controls.setBackground(ThemePalette.CARD_WHITE);

        cmbMatchTargetReport = new JComboBox<String>();
        ThemePalette.styleComboBox(cmbMatchTargetReport);
        cmbMatchTargetReport.setPreferredSize(new Dimension(320, 32));

        JButton btnMatchSelected = ThemePalette.createActionButton("Find Matches for Report", ThemePalette.PRIMARY_BLUE);
        btnMatchSelected.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runMatchesForComboSelection();
            }
        });

        JButton btnScanAll = ThemePalette.createActionButton("Scan All Active Lost vs Found", ThemePalette.SUCCESS_GREEN);
        btnScanAll.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runAllMatchesScan();
            }
        });

        controls.add(ThemePalette.createFormLabel("Active Report:"));
        controls.add(cmbMatchTargetReport);
        controls.add(btnMatchSelected);
        controls.add(btnScanAll);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(controls, BorderLayout.CENTER);

        matchTableModel = ThemePalette.createReadOnlyTableModel(MATCH_TABLE_COLUMNS);
        matchTable = ThemePalette.createStyledTable(matchTableModel);
        matchTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && matchTable.getSelectedRow() >= 0) {
                    handleViewMatchComparison();
                }
            }
        });
        JScrollPane scrollPane = ThemePalette.createModernScrollPane(matchTable);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(ThemePalette.CARD_WHITE);

        lblMatchStatus = new JLabel("Select an active report or click 'Scan All Active Lost vs Found' to detect matches (>= 50%).");
        lblMatchStatus.setFont(ThemePalette.FONT_LABEL);
        lblMatchStatus.setForeground(ThemePalette.TEXT_MUTED);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionButtons.setBackground(ThemePalette.CARD_WHITE);

        JButton btnCompareDetails = ThemePalette.createActionButton("View Match Comparison", ThemePalette.PRIMARY_BLUE);
        btnCompareDetails.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleViewMatchComparison();
            }
        });

        JButton btnResolvePair = ThemePalette.createActionButton("Mark Pair as Resolved", ThemePalette.SUCCESS_GREEN);
        btnResolvePair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleResolveMatchedPair();
            }
        });

        actionButtons.add(btnCompareDetails);
        actionButtons.add(btnResolvePair);

        bottomPanel.add(lblMatchStatus, BorderLayout.WEST);
        bottomPanel.add(actionButtons, BorderLayout.EAST);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 6: CLAIMS DESK (OWNERSHIP VERIFICATION WORKFLOW)
    // =========================================================================

    private JPanel createClaimsDeskPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(ThemePalette.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(ThemePalette.CARD_WHITE);

        JLabel title = new JLabel("Ownership Claims & Verification Desk");
        title.setFont(ThemePalette.FONT_SECTION);
        title.setForeground(ThemePalette.HEADER_NAVY);

        String desc = currentUser.hasAdminPrivileges()
                ? "Review submitted ownership proofs, verify claimant details, and approve or reject pending claims."
                : "Track ownership claims you have submitted. To claim an item, select it in Browse or Search and click 'Submit Claim'.";
        JLabel subtitle = new JLabel(desc);
        subtitle.setFont(ThemePalette.FONT_BODY);
        subtitle.setForeground(ThemePalette.TEXT_MUTED);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterRow.setBackground(ThemePalette.CARD_WHITE);

        cmbClaimFilter = new JComboBox<String>(new String[] {"All", "Pending", "Approved", "Rejected"});
        ThemePalette.styleComboBox(cmbClaimFilter);
        cmbClaimFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshClaimsTable();
            }
        });

        JButton btnRefreshClaims = ThemePalette.createActionButton("Refresh Claims", ThemePalette.SECONDARY_SLATE);
        btnRefreshClaims.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshClaimsTable();
            }
        });

        filterRow.add(ThemePalette.createFormLabel("Claim Status:"));
        filterRow.add(cmbClaimFilter);
        filterRow.add(btnRefreshClaims);

        JPanel titleGroup = new JPanel(new BorderLayout(2, 2));
        titleGroup.setBackground(ThemePalette.CARD_WHITE);
        titleGroup.add(title, BorderLayout.NORTH);
        titleGroup.add(subtitle, BorderLayout.SOUTH);

        topPanel.add(titleGroup, BorderLayout.NORTH);
        topPanel.add(filterRow, BorderLayout.SOUTH);

        claimTableModel = ThemePalette.createReadOnlyTableModel(CLAIM_TABLE_COLUMNS);
        claimTable = ThemePalette.createStyledTable(claimTableModel);
        claimTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && claimTable.getSelectedRow() >= 0) {
                    handleViewClaimDetails();
                }
            }
        });
        JScrollPane scrollPane = ThemePalette.createModernScrollPane(claimTable);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(ThemePalette.CARD_WHITE);

        lblClaimStatus = new JLabel("Showing 0 claim(s).");
        lblClaimStatus.setFont(ThemePalette.FONT_LABEL);
        lblClaimStatus.setForeground(ThemePalette.TEXT_MUTED);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionBar.setBackground(ThemePalette.CARD_WHITE);

        JButton btnViewClaim = ThemePalette.createActionButton("View Claim Details", ThemePalette.PRIMARY_BLUE);
        btnViewClaim.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleViewClaimDetails();
            }
        });

        JButton btnReceipt = ThemePalette.createOutlineButton("Handover Receipt", ThemePalette.INDIGO_ACCENT);
        btnReceipt.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleViewHandoverReceipt();
            }
        });

        JButton btnWithdrawClaim = ThemePalette.createActionButton("Withdraw Claim", ThemePalette.WARNING_AMBER);
        btnWithdrawClaim.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleWithdrawClaim();
            }
        });

        JButton btnApproveClaim = ThemePalette.createActionButton("Approve Claim", ThemePalette.SUCCESS_GREEN);
        btnApproveClaim.setEnabled(currentUser.hasAdminPrivileges());
        if (!currentUser.hasAdminPrivileges()) {
            btnApproveClaim.setToolTipText("Only Admin accounts can approve claims.");
        }
        btnApproveClaim.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleReviewClaim(true);
            }
        });

        JButton btnRejectClaim = ThemePalette.createActionButton("Reject Claim", ThemePalette.DANGER_RED);
        btnRejectClaim.setEnabled(currentUser.hasAdminPrivileges());
        if (!currentUser.hasAdminPrivileges()) {
            btnRejectClaim.setToolTipText("Only Admin accounts can reject claims.");
        }
        btnRejectClaim.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleReviewClaim(false);
            }
        });

        actionBar.add(btnViewClaim);
        actionBar.add(btnReceipt);
        actionBar.add(btnWithdrawClaim);
        actionBar.add(btnApproveClaim);
        actionBar.add(btnRejectClaim);

        bottomBar.add(lblClaimStatus, BorderLayout.WEST);
        bottomBar.add(actionBar, BorderLayout.EAST);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 7: ACTIVITY AUDIT LOG
    // =========================================================================

    private JPanel createActivityLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(ThemePalette.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(ThemePalette.CARD_WHITE);

        JLabel title = new JLabel("System Activity & Audit Log");
        title.setFont(ThemePalette.FONT_SECTION);
        title.setForeground(ThemePalette.HEADER_NAVY);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setBackground(ThemePalette.CARD_WHITE);

        cmbActivityFilter = new JComboBox<String>(new String[] {
            "ALL", "LOGIN", "REGISTER", "SUBMIT", "CLAIM", "RESOLVE", "DELETE", "EXPORT", "DEMO"
        });
        ThemePalette.styleComboBox(cmbActivityFilter);
        cmbActivityFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshActivityLogViews();
            }
        });

        JButton btnRefreshLog = ThemePalette.createActionButton("Refresh Log", ThemePalette.SECONDARY_SLATE);
        btnRefreshLog.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshActivityLogViews();
            }
        });

        JButton btnClearLog = ThemePalette.createActionButton("Clear Log", ThemePalette.DANGER_RED);
        btnClearLog.setEnabled(currentUser.hasAdminPrivileges());
        if (!currentUser.hasAdminPrivileges()) {
            btnClearLog.setToolTipText("Only Admin accounts can clear audit logs.");
        }
        btnClearLog.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleClearActivityLog();
            }
        });

        controls.add(ThemePalette.createFormLabel("Event Type:"));
        controls.add(cmbActivityFilter);
        controls.add(btnRefreshLog);
        controls.add(btnClearLog);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(controls, BorderLayout.SOUTH);

        activityTableModel = ThemePalette.createReadOnlyTableModel(ACTIVITY_TABLE_COLUMNS);
        activityTable = ThemePalette.createStyledTable(activityTableModel);
        JScrollPane scrollPane = ThemePalette.createModernScrollPane(activityTable);

        lblActivityStatus = new JLabel("Showing 0 event(s).");
        lblActivityStatus.setFont(ThemePalette.FONT_LABEL);
        lblActivityStatus.setForeground(ThemePalette.TEXT_MUTED);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(lblActivityStatus, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // REFRESH & DATA BINDING
    // =========================================================================

    private void refreshAllViews() {
        lblTotalReports.setText(String.valueOf(reportManager.getTotalReportsCount()));
        lblLostItems.setText(String.valueOf(reportManager.getLostReportsCount()));
        lblFoundItems.setText(String.valueOf(reportManager.getFoundReportsCount()));
        lblResolvedReports.setText(String.valueOf(reportManager.getResolvedReportsCount()));
        lblPendingClaims.setText(String.valueOf(claimManager.getPendingClaimsCountForUser(currentUser)));

        if (categoryChartPanel != null) {
            categoryChartPanel.setCategoryData(reportManager.getCategoryLostFoundCounts());
        }

        populateReportTable(browseTableModel, reportManager.getAllReports());
        updateBrowseInspector();
        executeSearch(false);
        refreshMatchTargetDropdown();
        refreshClaimsTable();
        refreshActivityLogViews();
        refreshNotificationBadge();
    }

    private void refreshNotificationBadge() {
        if (btnNotifications != null) {
            int unread = notificationManager.getUnreadCountForUser(currentUser);
            btnNotifications.setText("Alerts (" + unread + ")");
            btnNotifications.setForeground(unread > 0 ? ThemePalette.WARNING_AMBER : ThemePalette.TEXT_DARK);
        }
    }

    private void updateBrowseInspector() {
        if (lblInspectorTitle == null || lblInspectorPhoto == null || txtInspectorBody == null || browseTable == null) {
            return;
        }
        int row = browseTable.getSelectedRow();
        if (row < 0 || row >= browseTableModel.getRowCount()) {
            lblInspectorTitle.setText("Quick Item Preview");
            lblInspectorPhoto.setIcon(ItemImageHelper.createPlaceholderIcon(
                    "Select a Report", "Photo & details appear here", 230, 145));
            txtInspectorBody.setText("Click any row in the table to inspect item description, reporter, photo, and custody note.");
            return;
        }

        String reportId = String.valueOf(browseTableModel.getValueAt(row, 0));
        ItemReport report = reportManager.findReportById(reportId);
        if (report == null) {
            return;
        }

        lblInspectorTitle.setText(report.getReportId() + " - " + report.getItemName());
        ImageIcon icon = report.hasPhoto()
                ? ItemImageHelper.loadScaledIcon(report.getImagePath(), 230, 145)
                : null;
        if (icon == null) {
            icon = ItemImageHelper.createPlaceholderIcon("No Photo Attached", report.getCategory(), 230, 145);
        }
        lblInspectorPhoto.setIcon(icon);

        String extra = "";
        if (report instanceof LostItem) {
            extra = "Owner Note: " + ((LostItem) report).getOwnerNote();
        } else if (report instanceof FoundItem) {
            extra = "Custody: " + ((FoundItem) report).getCustodyLocation();
        }
        txtInspectorBody.setText(
                "Type      : " + report.getTypeLabel() + " (" + report.getStatus() + ")\n"
                + "Category  : " + report.getCategory() + "\n"
                + "Location  : " + report.getLocation() + "\n"
                + "Date      : " + report.getReportDate() + "\n"
                + "Reporter  : " + report.getReporterName() + " (" + report.getStudentId() + ")\n"
                + extra + "\n\n"
                + "Description:\n" + report.getDescription()
        );
        txtInspectorBody.setCaretPosition(0);
    }

    private void populateReportTable(DefaultTableModel model, ArrayList<ItemReport> list) {
        model.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            ItemReport r = list.get(i);
            model.addRow(new Object[] {
                r.getReportId(),
                r.getTypeLabel(),
                r.getItemName(),
                r.getCategory(),
                r.getLocation(),
                r.getReportDate(),
                r.getStatus()
            });
        }
    }

    private void executeSearch(boolean notifyWhenEmpty) {
        String keyword = txtSearchKeyword.getText();
        String filterOption = (String) cmbSearchFilter.getSelectedItem();
        String category = (String) cmbSearchCategory.getSelectedItem();

        ArrayList<ItemReport> results = reportManager.searchReports(
                keyword, category, filterOption, currentUser.getUniversityId()
        );
        populateReportTable(searchTableModel, results);

        if (results.isEmpty()) {
            lblSearchStatus.setText("No reports found matching your search.");
            if (notifyWhenEmpty) {
                JOptionPane.showMessageDialog(
                        this,
                        "No reports found matching your search criteria.",
                        "No Results",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } else {
            lblSearchStatus.setText("Showing " + results.size() + " matching report(s).");
        }
    }

    private void refreshClaimsTable() {
        if (claimTableModel == null) {
            return;
        }
        String filter = cmbClaimFilter == null ? "All" : String.valueOf(cmbClaimFilter.getSelectedItem());
        ArrayList<ClaimRequest> visible = claimManager.getClaimsForUser(currentUser);
        displayedClaims = new ArrayList<ClaimRequest>();

        claimTableModel.setRowCount(0);
        for (int i = 0; i < visible.size(); i++) {
            ClaimRequest c = visible.get(i);
            if (!"All".equalsIgnoreCase(filter) && !c.getStatus().equalsIgnoreCase(filter)) {
                continue;
            }
            displayedClaims.add(c);
            claimTableModel.addRow(new Object[] {
                c.getClaimId(),
                c.getReportId(),
                c.getItemName(),
                c.getReportType(),
                c.getClaimantName(),
                c.getClaimantStudentId(),
                c.getSubmittedDateTime(),
                c.getStatus()
            });
        }

        if (lblClaimStatus != null) {
            lblClaimStatus.setText("Showing " + displayedClaims.size() + " claim(s).");
        }
    }

    private void refreshActivityLogViews() {
        if (recentActivityModel != null) {
            recentActivityModel.setRowCount(0);
            ArrayList<ActivityLogEntry> recent = activityLogger.getRecentEntries(8);
            for (int i = 0; i < recent.size(); i++) {
                ActivityLogEntry e = recent.get(i);
                String timeOnly = e.getTimestamp().length() >= 19
                        ? e.getTimestamp().substring(11)
                        : e.getTimestamp();
                recentActivityModel.addRow(new Object[] {
                    timeOnly,
                    e.getActorUsername(),
                    e.getActionType(),
                    e.getSummary()
                });
            }
        }

        if (activityTableModel != null) {
            String filter = cmbActivityFilter == null ? "ALL" : String.valueOf(cmbActivityFilter.getSelectedItem());
            ArrayList<ActivityLogEntry> entries = activityLogger.filterEntries(filter);
            activityTableModel.setRowCount(0);
            for (int i = 0; i < entries.size(); i++) {
                ActivityLogEntry e = entries.get(i);
                activityTableModel.addRow(new Object[] {
                    e.getTimestamp(),
                    e.getActorUsername(),
                    e.getActorRole(),
                    e.getActionType(),
                    e.getSummary()
                });
            }
            if (lblActivityStatus != null) {
                lblActivityStatus.setText("Showing " + entries.size() + " audit event(s).");
            }
        }
    }

    // =========================================================================
    // REPORT, CLAIM, MATCH & PROFILE HANDLERS
    // =========================================================================

    private ItemReport getSelectedReportFromTable(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a report from the table first.",
                    "No Report Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        String reportId = String.valueOf(model.getValueAt(selectedRow, 0));
        ItemReport report = reportManager.findReportById(reportId);
        if (report == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "The selected report could not be found.",
                    "Report Not Found",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        return report;
    }

    private void handleViewDetails(JTable table, DefaultTableModel model) {
        ItemReport report = getSelectedReportFromTable(table, model);
        if (report == null) {
            return;
        }

        JPanel content = new JPanel(new BorderLayout(12, 12));
        ImageIcon photo = report.hasPhoto()
                ? ItemImageHelper.loadScaledIcon(report.getImagePath(), 220, 220)
                : null;
        if (photo == null) {
            photo = ItemImageHelper.createPlaceholderIcon("No Photo Attached", report.getTypeLabel() + " Item", 200, 180);
        }
        JLabel photoLabel = new JLabel(photo);
        photoLabel.setVerticalAlignment(SwingConstants.TOP);
        photoLabel.setBorder(BorderFactory.createLineBorder(ThemePalette.BORDER_LIGHT));

        JTextArea detailsArea = new JTextArea(report.getDetailsText());
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detailsArea.setBackground(ThemePalette.SUBTLE_SURFACE);
        detailsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = ThemePalette.createModernScrollPane(detailsArea);
        scrollPane.setPreferredSize(new Dimension(470, 310));

        content.add(photoLabel, BorderLayout.WEST);
        content.add(scrollPane, BorderLayout.CENTER);

        if (report.isResolved()) {
            String[] options = {"OK", "Resolution Receipt"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    content,
                    "Report Details - " + report.getReportId(),
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );
            if (choice == 1) {
                String receipt = HandoverReceiptGenerator.buildReportResolutionReceipt(report, currentUser);
                showReceiptDialog("Resolution Slip - " + report.getReportId(),
                        receipt, report.getReportId() + "_receipt.txt");
            }
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    content,
                    "Report Details - " + report.getReportId(),
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void handleEditReport(JTable table, DefaultTableModel model) {
        ItemReport report = getSelectedReportFromTable(table, model);
        if (report == null) {
            return;
        }
        if (!currentUser.canManageReport(report)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only Admin accounts or the original reporter can edit this report.",
                    "Authorization Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JPanel form = new JPanel(new BorderLayout(10, 10));
        form.setPreferredSize(new Dimension(470, 360));

        JPanel grid = new JPanel(new GridLayout(6, 2, 10, 8));
        JTextField txtItem = ThemePalette.createInputField();
        txtItem.setText(report.getItemName());

        JComboBox<String> cmbCat = new JComboBox<String>(ReportManager.ITEM_CATEGORIES);
        ThemePalette.styleComboBox(cmbCat);
        cmbCat.setSelectedItem(report.getCategory());

        JTextField txtLoc = ThemePalette.createInputField();
        txtLoc.setText(report.getLocation());

        JTextField txtDt = ThemePalette.createInputField();
        txtDt.setText(report.getReportDate());

        JTextField txtContact = ThemePalette.createInputField();
        txtContact.setText(report.getContactInfo());

        JTextField txtExtra = ThemePalette.createInputField();
        String extraLabel = (report instanceof LostItem) ? "Owner Note:" : "Custody Location:";
        if (report instanceof LostItem) {
            txtExtra.setText(((LostItem) report).getOwnerNote());
        } else if (report instanceof FoundItem) {
            txtExtra.setText(((FoundItem) report).getCustodyLocation());
        }

        grid.add(ThemePalette.createFormLabel("Item Name *:"));
        grid.add(txtItem);
        grid.add(ThemePalette.createFormLabel("Category *:"));
        grid.add(cmbCat);
        grid.add(ThemePalette.createFormLabel("Location *:"));
        grid.add(txtLoc);
        grid.add(ThemePalette.createFormLabel("Date (YYYY-MM-DD) *:"));
        grid.add(txtDt);
        grid.add(ThemePalette.createFormLabel("Contact Info:"));
        grid.add(txtContact);
        grid.add(ThemePalette.createFormLabel(extraLabel));
        grid.add(txtExtra);

        JPanel descBox = new JPanel(new BorderLayout(4, 4));
        descBox.add(ThemePalette.createFormLabel("Description *:"), BorderLayout.NORTH);
        JTextArea txtDesc = new JTextArea(report.getDescription(), 4, 30);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setFont(ThemePalette.FONT_BODY);
        descBox.add(ThemePalette.createModernScrollPane(txtDesc), BorderLayout.CENTER);

        form.add(grid, BorderLayout.NORTH);
        form.add(descBox, BorderLayout.CENTER);

        int option = JOptionPane.showConfirmDialog(
                this,
                form,
                "Edit Report - " + report.getReportId(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (option == JOptionPane.OK_OPTION) {
            try {
                reportManager.updateReportChecked(
                        report.getReportId(),
                        txtItem.getText(),
                        String.valueOf(cmbCat.getSelectedItem()),
                        txtDesc.getText(),
                        txtLoc.getText(),
                        txtDt.getText(),
                        txtContact.getText(),
                        txtExtra.getText(),
                        report.getImagePath()
                );
                activityLogger.log(currentUser, "EDIT_REPORT",
                        "Updated report " + report.getReportId() + " (" + txtItem.getText().trim() + ").");
                refreshAllViews();
                runAllMatchesScan();
                JOptionPane.showMessageDialog(
                        this,
                        "Report " + report.getReportId() + " updated successfully.",
                        "Report Updated",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleMarkResolved(JTable table, DefaultTableModel model) {
        ItemReport report = getSelectedReportFromTable(table, model);
        if (report == null) {
            return;
        }

        if (report.isResolved()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Report " + report.getReportId() + " is already marked as Resolved.",
                    "Already Resolved",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        if (!currentUser.canManageReport(report)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Students can only mark their own reports as Resolved.\n"
                    + "If this item belongs to you, click 'Submit Claim' to verify ownership.",
                    "Authorization Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Mark report " + report.getReportId() + " (" + report.getItemName() + ") as Resolved?",
                "Confirm Status Update",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                reportManager.updateStatusChecked(report.getReportId(), ItemReport.STATUS_RESOLVED);
                activityLogger.log(currentUser, "RESOLVE_REPORT",
                        "Marked " + report.getReportId() + " (" + report.getItemName() + ") as Resolved.");
                refreshAllViews();
                runAllMatchesScan();
                JOptionPane.showMessageDialog(
                        this,
                        "Report " + report.getReportId() + " marked as Resolved and saved.",
                        "Status Updated",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleDeleteReport(JTable table, DefaultTableModel model) {
        ItemReport report = getSelectedReportFromTable(table, model);
        if (report == null) {
            return;
        }

        if (!currentUser.canManageReport(report)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only Admin accounts or the original reporter can delete this report.",
                    "Authorization Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete report " + report.getReportId() + " (" + report.getItemName() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            try {
                reportManager.deleteReportChecked(report.getReportId());
                activityLogger.log(currentUser, "DELETE_REPORT",
                        "Deleted report " + report.getReportId() + " (" + report.getItemName() + ").");
                refreshAllViews();
                runAllMatchesScan();
                JOptionPane.showMessageDialog(
                        this,
                        "Report " + report.getReportId() + " deleted.",
                        "Report Deleted",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleSubmitClaim(JTable table, DefaultTableModel model) {
        ItemReport report = getSelectedReportFromTable(table, model);
        if (report == null) {
            return;
        }

        if (report.isResolved()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Report " + report.getReportId() + " is already Resolved and cannot be claimed.",
                    "Report Resolved",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        if (!currentUser.getUniversityId().isEmpty()
                && currentUser.getUniversityId().equalsIgnoreCase(report.getStudentId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "You cannot submit a claim for your own report.",
                    "Own Report",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setPreferredSize(new Dimension(420, 220));

        JLabel summary = new JLabel(
                "<html><b>Target Item:</b> " + report.getReportId() + " - " + report.getItemName()
                + "<br><b>Category:</b> " + report.getCategory()
                + " | <b>Location:</b> " + report.getLocation() + "</html>");
        summary.setFont(ThemePalette.FONT_BODY);

        JPanel contactRow = new JPanel(new BorderLayout(6, 4));
        JTextField txtClaimContact = ThemePalette.createInputField();
        txtClaimContact.setText(currentUser.getEmail());
        contactRow.add(ThemePalette.createFormLabel("Your Contact Info:"), BorderLayout.NORTH);
        contactRow.add(txtClaimContact, BorderLayout.CENTER);

        JPanel proofPanel = new JPanel(new BorderLayout(4, 4));
        proofPanel.add(ThemePalette.createFormLabel("Proof of Ownership * (Serial no, unique marks, contents):"),
                BorderLayout.NORTH);
        JTextArea txtProof = new JTextArea(4, 30);
        txtProof.setLineWrap(true);
        txtProof.setWrapStyleWord(true);
        txtProof.setFont(ThemePalette.FONT_BODY);
        proofPanel.add(ThemePalette.createModernScrollPane(txtProof), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(contactRow, BorderLayout.NORTH);
        center.add(proofPanel, BorderLayout.CENTER);

        form.add(summary, BorderLayout.NORTH);
        form.add(center, BorderLayout.CENTER);

        int option = JOptionPane.showConfirmDialog(
                this,
                form,
                "Submit Ownership Claim",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option == JOptionPane.OK_OPTION) {
            try {
                ClaimRequest claim = claimManager.submitClaimChecked(
                        report, currentUser, txtClaimContact.getText(), txtProof.getText()
                );
                activityLogger.log(currentUser, "SUBMIT_CLAIM",
                        "Submitted claim " + claim.getClaimId() + " for " + report.getReportId() + ".");
                notificationManager.notifyClaimSubmitted(claim);
                refreshAllViews();
                JOptionPane.showMessageDialog(
                        this,
                        "Ownership claim submitted successfully!\nClaim ID: " + claim.getClaimId()
                        + "\nTrack status under 'Claims Desk'.",
                        "Claim Submitted",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (AuthenticationException ex) {
                showDomainErrorDialog(ex);
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DuplicateRecordException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private ClaimRequest getSelectedClaim() {
        int row = claimTable.getSelectedRow();
        if (row < 0 || row >= displayedClaims.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a claim from the Claims Desk table first.",
                    "No Claim Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return displayedClaims.get(row);
    }

    private void handleViewClaimDetails() {
        ClaimRequest claim = getSelectedClaim();
        if (claim == null) {
            return;
        }

        JTextArea area = new JTextArea(claim.getDetailsText());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBackground(ThemePalette.SUBTLE_SURFACE);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(500, 320));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Claim Details - " + claim.getClaimId(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleWithdrawClaim() {
        ClaimRequest claim = getSelectedClaim();
        if (claim == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Withdraw pending claim " + claim.getClaimId() + " for " + claim.getReportId() + "?",
                "Withdraw Claim",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                claimManager.withdrawClaimChecked(claim.getClaimId(), currentUser);
                activityLogger.log(currentUser, "WITHDRAW_CLAIM",
                        "Withdrew claim " + claim.getClaimId() + " (" + claim.getReportId() + ").");
                refreshAllViews();
                JOptionPane.showMessageDialog(
                        this,
                        "Claim " + claim.getClaimId() + " withdrawn.",
                        "Claim Withdrawn",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (AuthenticationException ex) {
                showDomainErrorDialog(ex);
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleReviewClaim(boolean approve) {
        ClaimRequest claim = getSelectedClaim();
        if (claim == null) {
            return;
        }
        if (!currentUser.hasAdminPrivileges()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only Admin accounts can approve or reject claims.",
                    "Authorization Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (!claim.isPending()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Claim " + claim.getClaimId() + " has already been processed (" + claim.getStatus() + ").",
                    "Already Processed",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String actionTitle = approve ? "Approve Claim " + claim.getClaimId() : "Reject Claim " + claim.getClaimId();
        String promptMsg = approve
                ? "Approving will verify handover and mark report " + claim.getReportId() + " as Resolved.\nOptional Review Notes:"
                : "Enter reason / review notes for rejecting claim " + claim.getClaimId() + ":";

        String notes = JOptionPane.showInputDialog(this, promptMsg, actionTitle, JOptionPane.QUESTION_MESSAGE);
        if (notes == null) {
            return; // User cancelled
        }

        try {
            if (approve) {
                claimManager.approveClaimChecked(claim.getClaimId(), currentUser, notes, reportManager);
            } else {
                claimManager.rejectClaimChecked(claim.getClaimId(), currentUser, notes);
            }
            activityLogger.log(currentUser, approve ? "APPROVE_CLAIM" : "REJECT_CLAIM",
                    (approve ? "Approved" : "Rejected") + " claim " + claim.getClaimId()
                    + " for report " + claim.getReportId() + ".");
            notificationManager.notifyClaimReviewed(claim);
            refreshAllViews();
            runAllMatchesScan();
            JOptionPane.showMessageDialog(
                    this,
                    "Claim " + claim.getClaimId() + " " + (approve ? "approved" : "rejected") + " successfully.",
                    "Claim Updated",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (AuthenticationException ex) {
            showDomainErrorDialog(ex);
        } catch (InvalidInputException ex) {
            showDomainErrorDialog(ex);
        } catch (DataStorageException ex) {
            showDomainErrorDialog(ex);
        }
    }

    private void handleViewHandoverReceipt() {
        ClaimRequest claim = getSelectedClaim();
        if (claim == null) {
            return;
        }
        if (!claim.isApproved()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Handover receipts can only be generated for Approved claims.\nCurrent status: " + claim.getStatus(),
                    "Claim Not Approved",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        ItemReport linked = reportManager.findReportById(claim.getReportId());
        String receipt = HandoverReceiptGenerator.buildClaimHandoverReceipt(claim, linked);
        showReceiptDialog("Handover Receipt - " + claim.getClaimId(),
                receipt, claim.getClaimId() + "_handover_receipt.txt");
    }

    private void showReceiptDialog(String title, final String receiptText, final String defaultFilename) {
        final JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(620, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextArea area = new JTextArea(receiptText);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBackground(ThemePalette.SUBTLE_SURFACE);
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnCopy = ThemePalette.createOutlineButton("Copy Receipt", ThemePalette.PRIMARY_BLUE);
        btnCopy.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new StringSelection(receiptText), null);
                JOptionPane.showMessageDialog(dialog, "Receipt copied to clipboard!",
                        "Copied", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton btnSave = ThemePalette.createActionButton("Save .txt Receipt", ThemePalette.SUCCESS_GREEN);
        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new File(defaultFilename));
                if (chooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                    File f = chooser.getSelectedFile();
                    try {
                        HandoverReceiptGenerator.saveReceiptToFileChecked(receiptText, f);
                        activityLogger.log(currentUser, "EXPORT_RECEIPT",
                                "Saved handover receipt " + f.getName() + ".");
                        refreshActivityLogViews();
                        JOptionPane.showMessageDialog(dialog, "Saved receipt to:\n" + f.getAbsolutePath(),
                                "Receipt Saved", JOptionPane.INFORMATION_MESSAGE);
                    } catch (InvalidInputException ex) {
                        showDomainErrorDialog(ex);
                    } catch (DataStorageException ex) {
                        showDomainErrorDialog(ex);
                    }
                }
            }
        });

        JButton btnClose = ThemePalette.createActionButton("Close", ThemePalette.SECONDARY_SLATE);
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        buttons.add(btnCopy);
        buttons.add(btnSave);
        buttons.add(btnClose);

        dialog.add(ThemePalette.createModernScrollPane(area), BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleExportCsv(ArrayList<ItemReport> reports) {
        if (reports.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are no reports to export right now.",
                    "Export CSV",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Reports to CSV");
        chooser.setSelectedFile(new File("campus_lost_found_reports.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".csv")) {
                target = new File(target.getParentFile(), target.getName() + ".csv");
            }
            try {
                CsvExporter.exportReportsToCsvChecked(reports, target);
                activityLogger.log(currentUser, "EXPORT_CSV",
                        "Exported " + reports.size() + " report(s) to " + target.getName() + ".");
                refreshActivityLogViews();
                JOptionPane.showMessageDialog(
                        this,
                        "Exported " + reports.size() + " report(s) to:\n" + target.getAbsolutePath(),
                        "CSV Export Complete",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleFindMatches(JTable table, DefaultTableModel model) {
        ItemReport report = getSelectedReportFromTable(table, model);
        if (report == null) {
            return;
        }

        if (report.isResolved()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Report " + report.getReportId() + " is already Resolved.\nMatching only runs on Active reports.",
                    "Resolved Report",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        findAndDisplayMatchesFor(report, true);
        switchToTab(5);
    }

    private void refreshMatchTargetDropdown() {
        cmbMatchTargetReport.removeAllItems();
        ArrayList<ItemReport> all = reportManager.getAllReports();
        for (int i = 0; i < all.size(); i++) {
            ItemReport r = all.get(i);
            if (!r.isResolved()) {
                cmbMatchTargetReport.addItem(r.getReportId() + " | " + r.getTypeLabel() + " - " + r.getItemName());
            }
        }
        if (cmbMatchTargetReport.getItemCount() == 0) {
            cmbMatchTargetReport.addItem("No active reports available");
        }
    }

    private void runMatchesForComboSelection() {
        String selected = (String) cmbMatchTargetReport.getSelectedItem();
        if (selected == null || !selected.contains("|")) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are no active reports to match right now.",
                    "No Active Reports",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String reportId = selected.substring(0, selected.indexOf("|")).trim();
        ItemReport target = reportManager.findReportById(reportId);
        if (target == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selected report could not be found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        findAndDisplayMatchesFor(target, true);
    }

    private void findAndDisplayMatchesFor(ItemReport targetReport, boolean showPopupIfEmpty) {
        currentMatchResults = matchEngine.findMatches(targetReport, reportManager.getAllReports());
        populateMatchTable(currentMatchResults);

        if (currentMatchResults.isEmpty()) {
            lblMatchStatus.setText("No potential matches (>= 50%) found for " + targetReport.getReportId() + ".");
            if (showPopupIfEmpty) {
                JOptionPane.showMessageDialog(
                        this,
                        "No potential matches scoring 50% or higher were found for "
                        + targetReport.getReportId() + " (" + targetReport.getItemName() + ").",
                        "No Matches Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } else {
            lblMatchStatus.setText("Found " + currentMatchResults.size()
                    + " potential match(es) for " + targetReport.getReportId()
                    + " (" + targetReport.getItemName() + "), sorted highest to lowest.");
        }
    }

    private void runAllMatchesScan() {
        currentMatchResults = matchEngine.findAllMatches(reportManager.getAllReports());
        populateMatchTable(currentMatchResults);

        if (currentMatchResults.isEmpty()) {
            lblMatchStatus.setText("No potential matches (>= 50%) found across active Lost and Found reports.");
        } else {
            lblMatchStatus.setText("All Active Scan: Found " + currentMatchResults.size()
                    + " potential match(es) sorted from highest to lowest.");
        }
    }

    private void populateMatchTable(ArrayList<MatchResult> matches) {
        matchTableModel.setRowCount(0);
        for (int i = 0; i < matches.size(); i++) {
            MatchResult mr = matches.get(i);
            matchTableModel.addRow(new Object[] {
                mr.getFormattedPercentage(),
                mr.getLostReport().getReportId(),
                mr.getLostReport().getItemName(),
                mr.getFoundReport().getReportId(),
                mr.getFoundReport().getItemName(),
                mr.getLostReport().getCategory(),
                mr.getScoreBreakdown()
            });
        }
    }

    private MatchResult getSelectedMatchResult() {
        int selectedRow = matchTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= currentMatchResults.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a match row from the matching table first.",
                    "No Match Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return currentMatchResults.get(selectedRow);
    }

    private void handleViewMatchComparison() {
        MatchResult mr = getSelectedMatchResult();
        if (mr == null) {
            return;
        }

        String comparisonText = "OVERALL MATCH SCORE: " + mr.getFormattedPercentage() + "\n"
                + "Breakdown -> Category: " + String.format("%.1f/35", mr.getCategoryScore())
                + " | Item Name: " + String.format("%.1f/40", mr.getItemNameScore())
                + " | Description: " + String.format("%.1f/15", mr.getDescriptionScore())
                + " | Location: " + String.format("%.1f/10", mr.getLocationScore()) + "\n\n"
                + "================ LOST ITEM REPORT ================\n"
                + mr.getLostReport().getDetailsText() + "\n\n"
                + "================ FOUND ITEM REPORT ===============\n"
                + mr.getFoundReport().getDetailsText();

        JTextArea area = new JTextArea(comparisonText);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBackground(ThemePalette.SUBTLE_SURFACE);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(560, 420));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Match Comparison (" + mr.getFormattedPercentage() + ")",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleResolveMatchedPair() {
        MatchResult mr = getSelectedMatchResult();
        if (mr == null) {
            return;
        }

        if (!currentUser.hasAdminPrivileges()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only Admin coordinators can resolve a matched pair directly.\n"
                    + "Please submit an ownership claim on the Found report so the Campus Desk can verify handover.",
                    "Coordinator Authorization Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String lostId = mr.getLostReport().getReportId();
        String foundId = mr.getFoundReport().getReportId();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Mark BOTH " + lostId + " and " + foundId + " as Resolved?",
                "Resolve Matched Pair",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                reportManager.updateStatusChecked(lostId, ItemReport.STATUS_RESOLVED);
                reportManager.updateStatusChecked(foundId, ItemReport.STATUS_RESOLVED);
                activityLogger.log(currentUser, "RESOLVE_PAIR",
                        "Resolved matched pair " + lostId + " <-> " + foundId + ".");
                refreshAllViews();
                runAllMatchesScan();
                JOptionPane.showMessageDialog(
                        this,
                        "Both " + lostId + " and " + foundId + " have been marked as Resolved!",
                        "Match Resolved",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleLoadSampleData() {
        int added = reportManager.loadSampleDemoData();
        if (added > 0) {
            activityLogger.log(currentUser, "LOAD_DEMO",
                    "Loaded " + added + " sample Lost and Found reports.");
        }
        refreshAllViews();
        runAllMatchesScan();
        if (added > 0) {
            JOptionPane.showMessageDialog(
                    this,
                    added + " sample Lost and Found reports were added and saved.\n"
                    + "Check 'Browse All Reports' or 'Intelligent Matcher' to explore them!",
                    "Sample Data Loaded",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Sample demo reports are already loaded in the system.",
                    "Sample Data",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void handleClearActivityLog() {
        if (!currentUser.hasAdminPrivileges()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only Admin accounts can clear audit logs.",
                    "Authorization Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Clear all existing system audit log entries?",
                "Clear Audit Log",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                activityLogger.clearLogsChecked(currentUser);
                refreshActivityLogViews();
            } catch (AuthenticationException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleShowProfileDialog() {
        new ProfileDialog(this, currentUser, new Runnable() {
            @Override
            public void run() {
                handleChangePasswordDialog();
            }
        }).setVisible(true);
    }

    private void handleChangePasswordDialog() {
        JPanel pwdPanel = new JPanel(new GridLayout(3, 2, 10, 8));
        JPasswordField txtCurrent = ThemePalette.createPasswordField();
        JPasswordField txtNew = ThemePalette.createPasswordField();
        JPasswordField txtConfirm = ThemePalette.createPasswordField();

        pwdPanel.add(ThemePalette.createFormLabel("Current Password:"));
        pwdPanel.add(txtCurrent);
        pwdPanel.add(ThemePalette.createFormLabel("New Password (6+ chars):"));
        pwdPanel.add(txtNew);
        pwdPanel.add(ThemePalette.createFormLabel("Confirm New Password:"));
        pwdPanel.add(txtConfirm);

        int option = JOptionPane.showConfirmDialog(
                this,
                pwdPanel,
                "Change Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (option == JOptionPane.OK_OPTION) {
            try {
                authManager.changePasswordChecked(
                        currentUser,
                        new String(txtCurrent.getPassword()),
                        new String(txtNew.getPassword()),
                        new String(txtConfirm.getPassword())
                );
                activityLogger.log(currentUser, "PASSWORD_CHANGE",
                        "Updated account password for " + currentUser.getUsername() + ".");
                refreshActivityLogViews();
                JOptionPane.showMessageDialog(
                        this,
                        "Password updated successfully.",
                        "Password Changed",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (AuthenticationException ex) {
                showDomainErrorDialog(ex);
            } catch (InvalidInputException ex) {
                showDomainErrorDialog(ex);
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }
    }

    private void handleNotificationsDialog() {
        final JDialog dialog = new JDialog(this, "Notifications & Match Alerts", true);
        dialog.setSize(760, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        final DefaultTableModel nModel = ThemePalette.createReadOnlyTableModel(new String[] {
            "ID", "Status", "Type", "Title", "Message", "Time"
        });
        final JTable nTable = ThemePalette.createStyledTable(nModel);
        final ArrayList<NotificationItem> items = notificationManager.getNotificationsForUser(currentUser);
        for (int i = 0; i < items.size(); i++) {
            NotificationItem item = items.get(i);
            nModel.addRow(new Object[] {
                item.getNotificationId(),
                item.getReadStatusLabel(),
                item.getCategory(),
                item.getTitle(),
                item.getMessage(),
                item.getCreatedAt()
            });
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnMarkRead = ThemePalette.createActionButton("Mark Selected Read", ThemePalette.PRIMARY_BLUE);
        btnMarkRead.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = nTable.getSelectedRow();
                if (row >= 0 && row < items.size()) {
                    NotificationItem sel = items.get(row);
                    notificationManager.markAsRead(sel.getNotificationId());
                    nModel.setValueAt("Read", row, 1);
                    refreshNotificationBadge();
                }
            }
        });

        JButton btnMarkAll = ThemePalette.createActionButton("Mark All Read", ThemePalette.SUCCESS_GREEN);
        btnMarkAll.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                notificationManager.markAllAsRead(currentUser);
                for (int r = 0; r < nModel.getRowCount(); r++) {
                    nModel.setValueAt("Read", r, 1);
                }
                refreshNotificationBadge();
            }
        });

        JButton btnClose = ThemePalette.createActionButton("Close", ThemePalette.SECONDARY_SLATE);
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        buttons.add(btnMarkRead);
        buttons.add(btnMarkAll);
        buttons.add(btnClose);

        dialog.add(new JScrollPane(nTable), BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleUsersDirectoryDialog() {
        if (!currentUser.hasAdminPrivileges()) {
            return;
        }
        final JDialog dialog = new JDialog(this, "Campus User Accounts Directory", true);
        dialog.setSize(740, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        DefaultTableModel uModel = ThemePalette.createReadOnlyTableModel(new String[] {
            "Username", "Role", "Full Name", "University ID", "Department", "Email", "Joined"
        });
        ArrayList<UserAccount> users = authManager.getAllUsers();
        for (int i = 0; i < users.size(); i++) {
            UserAccount u = users.get(i);
            uModel.addRow(new Object[] {
                u.getUsername(),
                u.getRoleLabel(),
                u.getFullName(),
                u.getDisplayId(),
                u.getDepartment(),
                u.getEmail(),
                u.getCreatedDate()
            });
        }
        JTable uTable = ThemePalette.createStyledTable(uModel);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));
        JLabel countLabel = new JLabel("Total registered campus accounts: " + users.size());
        countLabel.setFont(ThemePalette.FONT_LABEL);
        JButton btnClose = ThemePalette.createActionButton("Close", ThemePalette.SECONDARY_SLATE);
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        footer.add(countLabel, BorderLayout.WEST);
        footer.add(btnClose, BorderLayout.EAST);

        dialog.add(new JScrollPane(uTable), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showDomainErrorDialog(CampusSystemException ex) {
        if (ex == null) {
            return;
        }
        String title = "Notice [" + ex.getErrorCode() + "]";
        int msgType = JOptionPane.WARNING_MESSAGE;
        if (ex instanceof DataStorageException) {
            title = "Storage Error [" + ex.getErrorCode() + "]";
            msgType = JOptionPane.ERROR_MESSAGE;
        } else if (ex instanceof AuthenticationException) {
            title = "Authentication Error [" + ex.getErrorCode() + "]";
        } else if (ex instanceof InvalidInputException) {
            title = "Validation Error [" + ex.getErrorCode() + "]";
        } else if (ex instanceof DuplicateRecordException) {
            title = "Duplicate Record [" + ex.getErrorCode() + "]";
        }
        JOptionPane.showMessageDialog(this, ex.getFormattedMessage(), title, msgType);
    }

    private void stopWebPortalSilently() {
        if (webPortalServer != null) {
            webPortalServer.stop();
        }
        if (btnMobileWeb != null) {
            btnMobileWeb.setText("Mobile / Web");
        }
    }

    private void handleMobileWebPortalDialog() {
        if (webPortalServer == null || !webPortalServer.isRunning()) {
            try {
                webPortalServer = new WebPortalServer(
                        reportManager, authManager, claimManager,
                        activityLogger, notificationManager, WebPortalServer.DEFAULT_PORT
                );
                webPortalServer.start();
                btnMobileWeb.setText("Web :" + webPortalServer.getPort());
                activityLogger.log(currentUser, "START_WEB_PORTAL",
                        "Started Mobile & PC Web App on port " + webPortalServer.getPort() + ".");
                refreshActivityLogViews();
            } catch (DataStorageException ex) {
                showDomainErrorDialog(ex);
            }
        }

        final JDialog dialog = new JDialog(this, "Mobile & PC Web App (PWA)", true);
        dialog.setSize(620, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));
        dialog.getContentPane().setBackground(ThemePalette.BG_LIGHT);

        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(12, 12));

        JPanel topInfo = new JPanel(new BorderLayout(4, 6));
        topInfo.setBackground(ThemePalette.CARD_WHITE);

        JLabel title = new JLabel("Campus Lost & Found - Mobile & PC Web App");
        title.setFont(ThemePalette.FONT_SECTION);
        title.setForeground(ThemePalette.HEADER_NAVY);

        final JLabel statusLbl = new JLabel();
        statusLbl.setFont(ThemePalette.FONT_LABEL);

        JPanel portBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        portBar.setBackground(ThemePalette.CARD_WHITE);
        final JTextField txtPort = ThemePalette.createInputField();
        txtPort.setColumns(7);
        int currentPort = (webPortalServer != null && webPortalServer.isRunning())
                ? webPortalServer.getPort()
                : WebPortalServer.DEFAULT_PORT;
        txtPort.setText(String.valueOf(currentPort));

        JButton btnStart = ThemePalette.createActionButton("Start / Restart", ThemePalette.SUCCESS_GREEN);
        JButton btnStop = ThemePalette.createActionButton("Stop Server", ThemePalette.DANGER_RED);

        portBar.add(ThemePalette.createFormLabel("Port:"));
        portBar.add(txtPort);
        portBar.add(btnStart);
        portBar.add(btnStop);

        topInfo.add(title, BorderLayout.NORTH);
        topInfo.add(statusLbl, BorderLayout.CENTER);
        topInfo.add(portBar, BorderLayout.SOUTH);

        final JTextArea urlsArea = new JTextArea();
        urlsArea.setEditable(false);
        urlsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        urlsArea.setBackground(ThemePalette.SUBTLE_SURFACE);
        urlsArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        final Runnable refreshPortalView = new Runnable() {
            @Override
            public void run() {
                boolean active = webPortalServer != null && webPortalServer.isRunning();
                if (active) {
                    statusLbl.setText("Status: RUNNING on port " + webPortalServer.getPort()
                            + " (live sync with Desktop OOP data)");
                    statusLbl.setForeground(ThemePalette.SUCCESS_GREEN);
                    btnMobileWeb.setText("Web :" + webPortalServer.getPort());
                    StringBuilder sb = new StringBuilder();
                    sb.append("OPEN ON PC BROWSER (supports Chrome/Edge App Install):\n");
                    ArrayList<String> urls = webPortalServer.getAccessUrls();
                    sb.append("  ").append(urls.get(0)).append("\n\n");
                    sb.append("OPEN ON MOBILE PHONE / TABLET (same Wi-Fi network):\n");
                    if (urls.size() > 1) {
                        for (int i = 1; i < urls.size(); i++) {
                            sb.append("  ").append(urls.get(i)).append("\n");
                        }
                    } else {
                        sb.append("  Use your PC's Wi-Fi IPv4 address on port ")
                          .append(webPortalServer.getPort()).append("\n");
                    }
                    sb.append("\nTIP: On iPhone Safari -> Share -> Add to Home Screen.\n");
                    sb.append("     On Android/Desktop Chrome/Edge -> Install App.");
                    urlsArea.setText(sb.toString());
                } else {
                    statusLbl.setText("Status: STOPPED");
                    statusLbl.setForeground(ThemePalette.DANGER_RED);
                    btnMobileWeb.setText("Mobile / Web");
                    urlsArea.setText("Server is currently stopped.\nClick 'Start / Restart' above to launch on PC and Mobile Wi-Fi.");
                }
            }
        };
        refreshPortalView.run();

        btnStart.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int parsedPort = Integer.parseInt(txtPort.getText().trim());
                    if (parsedPort < 1024 || parsedPort > 65535) {
                        throw new InvalidInputException(
                                "Please enter a port number between 1024 and 65535.");
                    }
                    stopWebPortalSilently();
                    webPortalServer = new WebPortalServer(
                            reportManager, authManager, claimManager,
                            activityLogger, notificationManager, parsedPort
                    );
                    webPortalServer.start();
                    activityLogger.log(currentUser, "START_WEB_PORTAL",
                            "Started Mobile & PC Web App on port " + webPortalServer.getPort() + ".");
                    refreshActivityLogViews();
                    refreshPortalView.run();
                } catch (NumberFormatException ex) {
                    showDomainErrorDialog(new InvalidInputException(
                            "Port must be a valid integer between 1024 and 65535.", ex));
                } catch (CampusSystemException ex) {
                    showDomainErrorDialog(ex);
                    refreshPortalView.run();
                }
            }
        });

        btnStop.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopWebPortalSilently();
                activityLogger.log(currentUser, "STOP_WEB_PORTAL", "Stopped Mobile & PC Web App.");
                refreshActivityLogViews();
                refreshPortalView.run();
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        footer.setBackground(ThemePalette.CARD_WHITE);

        JButton btnOpenBrowser = ThemePalette.createActionButton("Open in PC Browser", ThemePalette.PRIMARY_BLUE);
        btnOpenBrowser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (webPortalServer == null || !webPortalServer.isRunning()) {
                    JOptionPane.showMessageDialog(dialog, "Please start the web server first.",
                            "Server Stopped", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String url = "http://localhost:" + webPortalServer.getPort();
                try {
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().browse(URI.create(url));
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Open in browser: " + url,
                                "Browser URL", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Could not launch browser automatically.\nURL: " + url,
                            "Browser Notice", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        JButton btnCopyUrl = ThemePalette.createOutlineButton("Copy Share URL", ThemePalette.INDIGO_ACCENT);
        btnCopyUrl.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (webPortalServer == null || !webPortalServer.isRunning()) {
                    JOptionPane.showMessageDialog(dialog, "Please start the web server first.",
                            "Server Stopped", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ArrayList<String> urls = webPortalServer.getAccessUrls();
                String shareUrl = urls.size() > 1 ? urls.get(1) : urls.get(0);
                Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new StringSelection(shareUrl), null);
                JOptionPane.showMessageDialog(dialog, "Copied URL to clipboard:\n" + shareUrl,
                        "URL Copied", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton btnRefreshDesktop = ThemePalette.createOutlineButton("Sync Desktop Views", ThemePalette.SECONDARY_SLATE);
        btnRefreshDesktop.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAllViews();
            }
        });

        JButton btnClose = ThemePalette.createActionButton("Close", ThemePalette.SECONDARY_SLATE);
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAllViews();
                dialog.dispose();
            }
        });

        footer.add(btnRefreshDesktop);
        footer.add(btnCopyUrl);
        footer.add(btnOpenBrowser);
        footer.add(btnClose);

        card.add(topInfo, BorderLayout.NORTH);
        card.add(ThemePalette.createModernScrollPane(urlsArea), BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ThemePalette.BG_LIGHT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        wrapper.add(card, BorderLayout.CENTER);

        dialog.add(wrapper, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Sign out of " + currentUser.getFullName() + " (" + currentUser.getRoleLabel() + ")?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            stopWebPortalSilently();
            activityLogger.log(currentUser, "LOGOUT", currentUser.getFullName() + " signed out.");
            LoginFrame login = new LoginFrame(reportManager, authManager, claimManager,
                    activityLogger, notificationManager);
            login.setVisible(true);
            dispose();
        }
    }

    public UserAccount getCurrentUser() {
        return currentUser;
    }
}
