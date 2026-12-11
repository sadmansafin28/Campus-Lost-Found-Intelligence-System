package campuslostfound;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
/**
 * Split-screen Login and Student Registration interface for the Campus Lost & Found System.
 * Authenticates StudentUser and StaffUser accounts via AuthManager before launching
 * the main workspace.
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";

    private final ReportManager reportManager;
    private final AuthManager authManager;
    private final ClaimManager claimManager;
    private final ActivityLogger activityLogger;
    private final NotificationManager notificationManager;

    private CardLayout cardLayout;
    private JPanel rightCardsPanel;

    // Sign-in form fields
    private JTextField txtLoginUsername;
    private JPasswordField txtLoginPassword;
    private char defaultEchoChar;
    private JCheckBox chkShowPassword;
    private JLabel lblLoginError;
    private JButton btnSignIn;

    // Registration form fields
    private JTextField txtRegFullName;
    private JTextField txtRegStudentId;
    private JTextField txtRegDepartment;
    private JTextField txtRegProgram;
    private JTextField txtRegEmail;
    private JTextField txtRegUsername;
    private JPasswordField txtRegPassword;
    private JPasswordField txtRegConfirmPassword;
    private JLabel lblRegisterError;
    private JButton btnRegisterSubmit;

    // Optional hook for tests to inspect launched GUI
    private CampusLostFoundGUI launchedGui;

    /**
     * Default constructor initializing standard local data managers.
     */
    public LoginFrame() {
        this(new ReportManager(), new AuthManager(), new ClaimManager(),
                new ActivityLogger(), new NotificationManager());
    }

    /**
     * Backward-compatible 4-argument constructor.
     */
    public LoginFrame(ReportManager reportManager, AuthManager authManager,
                      ClaimManager claimManager, ActivityLogger activityLogger) {
        this(reportManager, authManager, claimManager, activityLogger, new NotificationManager());
    }

    /**
     * Parameterized constructor accepting shared manager instances (used on logout or testing).
     */
    public LoginFrame(ReportManager reportManager, AuthManager authManager,
                      ClaimManager claimManager, ActivityLogger activityLogger,
                      NotificationManager notificationManager) {
        this.reportManager = reportManager != null ? reportManager : new ReportManager();
        this.authManager = authManager != null ? authManager : new AuthManager();
        this.claimManager = claimManager != null ? claimManager : new ClaimManager();
        this.activityLogger = activityLogger != null ? activityLogger : new ActivityLogger();
        this.notificationManager = notificationManager != null
                ? notificationManager
                : new NotificationManager();

        initializeFrame();
        buildLayout();
        checkStartupErrors();
    }

    private void initializeFrame() {
        setTitle("Sign In - Campus Lost and Found Intelligent System");
        setIconImages(ThemePalette.createAppIconImages());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(940, 600);
        setMinimumSize(new Dimension(840, 540));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemePalette.BG_LIGHT);
    }

    private void buildLayout() {
        add(createBrandingPanel(), BorderLayout.WEST);

        JPanel rightContainer = new JPanel(new GridBagLayout());
        rightContainer.setBackground(ThemePalette.BG_LIGHT);
        rightContainer.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        cardLayout = new CardLayout();
        rightCardsPanel = new JPanel(cardLayout);
        rightCardsPanel.setBackground(ThemePalette.BG_LIGHT);
        rightCardsPanel.setPreferredSize(new Dimension(470, 500));

        rightCardsPanel.add(createLoginCard(), CARD_LOGIN);
        rightCardsPanel.add(createRegisterCard(), CARD_REGISTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        rightContainer.add(rightCardsPanel, gbc);

        add(rightContainer, BorderLayout.CENTER);
        showLoginCard();
    }

    // ===== Temporary stubs: replaced in the next parts =====

    private JPanel createBrandingPanel() {
        JPanel brandPanel = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(10, 6, 18), 0, getHeight(), new Color(34, 14, 62)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Quiet dot-grid texture + soft brand glow
                g2.setColor(new Color(255, 255, 255, 10));
                for (int gy = 12; gy < getHeight(); gy += 22) {
                    for (int gx = 12; gx < getWidth(); gx += 22) {
                        g2.fillOval(gx, gy, 2, 2);
                    }
                }
                g2.setPaint(new java.awt.RadialGradientPaint(
                        new java.awt.geom.Point2D.Float(getWidth(), getHeight()), 260f,
                        new float[]{0f, 1f},
                        new Color[]{new Color(168, 85, 247, 70), new Color(168, 85, 247, 0)}));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };
        brandPanel.setPreferredSize(new Dimension(355, 0));
        brandPanel.setLayout(new BorderLayout());
        brandPanel.setBorder(BorderFactory.createEmptyBorder(30, 28, 26, 28));

        JPanel topContent = new JPanel();
        topContent.setOpaque(false);
        topContent.setLayout(new BoxLayout(topContent, BoxLayout.Y_AXIS));

        // Logo + wordmark
        JPanel emblemHolder = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        emblemHolder.setOpaque(false);
        emblemHolder.add(ThemePalette.createLogoComponent(44));
        JLabel wordmark = new JLabel("<html><span style='font-size:13px;font-weight:bold;color:#FFFFFF'>Campus Lost &amp; Found</span><br>"
                + "<span style='font-size:9px;color:#B7A5DA'>INTELLIGENT RECOVERY SYSTEM</span></html>");
        wordmark.setFont(ThemePalette.FONT_BODY);
        wordmark.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        emblemHolder.add(wordmark);
        emblemHolder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        emblemHolder.setAlignmentX(LEFT_ALIGNMENT);

        JLabel heroTitle = new JLabel("<html>Every lost item,<br>one step closer to home.</html>");
        heroTitle.setFont(ThemePalette.FONT_HERO);
        heroTitle.setForeground(Color.WHITE);
        heroTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel heroSub = new JLabel("<html>The campus recovery desk: report, match,<br>verify and hand over in one place.</html>");
        heroSub.setFont(ThemePalette.FONT_BODY);
        heroSub.setForeground(ThemePalette.HEADER_SUBTITLE);
        heroSub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel features = new JLabel(
                "<html><br>"
                        + "<span style='color:#A855F7'>&#9679;</span>&nbsp; Smart lost-vs-found matching<br><br>"
                        + "<span style='color:#A855F7'>&#9679;</span>&nbsp; Ownership verification &amp; claims desk<br><br>"
                        + "<span style='color:#A855F7'>&#9679;</span>&nbsp; Student &amp; coordinator roles<br><br>"
                        + "<span style='color:#A855F7'>&#9679;</span>&nbsp; Desktop app + mobile/PC web portal"
                        + "</html>");
        features.setFont(ThemePalette.FONT_BODY);
        features.setForeground(new Color(214, 200, 240));
        features.setAlignmentX(LEFT_ALIGNMENT);

        topContent.add(emblemHolder);
        topContent.add(Box.createVerticalStrut(34));
        topContent.add(heroTitle);
        topContent.add(Box.createVerticalStrut(8));
        topContent.add(heroSub);
        topContent.add(Box.createVerticalStrut(12));
        topContent.add(features);

        brandPanel.add(topContent, BorderLayout.NORTH);
        return brandPanel;
    }

    private JPanel createLoginCard() {
        return new JPanel();
    }

    private JPanel createRegisterCard() {
        return new JPanel();
    }

    private void showLoginCard() {
        cardLayout.show(rightCardsPanel, CARD_LOGIN);
    }

    private void checkStartupErrors() {
    }
}