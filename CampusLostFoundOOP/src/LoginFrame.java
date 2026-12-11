package campuslostfound;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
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
        return new JPanel();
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