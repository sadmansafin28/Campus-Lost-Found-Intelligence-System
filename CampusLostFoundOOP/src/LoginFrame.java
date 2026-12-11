package campuslostfound;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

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
        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(12, 12));
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 22, 28));

        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setBackground(ThemePalette.CARD_WHITE);
        JLabel title = new JLabel("Welcome Back");
        title.setFont(ThemePalette.FONT_HERO);
        title.setForeground(ThemePalette.TEXT_DARK);

        JLabel subtitle = new JLabel("Sign in with your campus account to continue.");
        subtitle.setFont(ThemePalette.FONT_BODY);
        subtitle.setForeground(ThemePalette.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel();
        formPanel.setBackground(ThemePalette.CARD_WHITE);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        txtLoginUsername = ThemePalette.createInputField();
        txtLoginUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtLoginUsername.setAlignmentX(LEFT_ALIGNMENT);

        txtLoginPassword = ThemePalette.createPasswordField();
        txtLoginPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtLoginPassword.setAlignmentX(LEFT_ALIGNMENT);
        defaultEchoChar = txtLoginPassword.getEchoChar();

        chkShowPassword = new JCheckBox("Show password");
        chkShowPassword.setFont(ThemePalette.FONT_SMALL);
        chkShowPassword.setBackground(ThemePalette.CARD_WHITE);
        chkShowPassword.setForeground(ThemePalette.TEXT_MUTED);
        chkShowPassword.setAlignmentX(LEFT_ALIGNMENT);
        chkShowPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtLoginPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : defaultEchoChar);
            }
        });

        lblLoginError = new JLabel(" ");
        lblLoginError.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));
        lblLoginError.setForeground(ThemePalette.DANGER_RED);
        lblLoginError.setAlignmentX(LEFT_ALIGNMENT);

        btnSignIn = ThemePalette.createActionButton("Sign In", ThemePalette.PRIMARY_BLUE);
        btnSignIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnSignIn.setAlignmentX(LEFT_ALIGNMENT);
        btnSignIn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSignIn();
            }
        });

        JLabel lblUser = ThemePalette.createFormLabel("Username");
        lblUser.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblPass = ThemePalette.createFormLabel("Password");
        lblPass.setAlignmentX(LEFT_ALIGNMENT);

        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(lblUser);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(txtLoginUsername);
        formPanel.add(Box.createVerticalStrut(14));
        formPanel.add(lblPass);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(txtLoginPassword);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(chkShowPassword);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(lblLoginError);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(btnSignIn);

        // Register toggle
        JPanel footer = new JPanel(new BorderLayout(8, 10));
        footer.setBackground(ThemePalette.CARD_WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemePalette.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)
        ));

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        registerRow.setBackground(ThemePalette.CARD_WHITE);
        JLabel lblNew = new JLabel("New to campus portal?");
        lblNew.setFont(ThemePalette.FONT_BODY);
        lblNew.setForeground(ThemePalette.TEXT_MUTED);

        JButton btnGoRegister = new JButton("Create Student Account");
        btnGoRegister.setFont(ThemePalette.FONT_LABEL);
        btnGoRegister.setForeground(ThemePalette.PRIMARY_BLUE);
        btnGoRegister.setContentAreaFilled(false);
        btnGoRegister.setBorderPainted(false);
        btnGoRegister.setFocusPainted(false);
        btnGoRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGoRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRegisterCard();
            }
        });

        registerRow.add(lblNew);
        registerRow.add(btnGoRegister);

        footer.add(registerRow, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createRegisterCard() {
        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JPanel header = new JPanel(new BorderLayout(2, 2));
        header.setBackground(ThemePalette.CARD_WHITE);
        JLabel title = new JLabel("Create Student Account");
        title.setFont(ThemePalette.FONT_TITLE);
        title.setForeground(ThemePalette.HEADER_NAVY);
        JLabel sub = new JLabel("Fields marked * are required. Minimum 6-character password.");
        sub.setFont(ThemePalette.FONT_SMALL);
        sub.setForeground(ThemePalette.TEXT_MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);

        JPanel grid = new JPanel(new GridLayout(8, 2, 10, 8));
        grid.setBackground(ThemePalette.CARD_WHITE);

        txtRegFullName = ThemePalette.createInputField();
        txtRegStudentId = ThemePalette.createInputField();
        txtRegDepartment = ThemePalette.createInputField();
        txtRegProgram = ThemePalette.createInputField();
        txtRegEmail = ThemePalette.createInputField();
        txtRegUsername = ThemePalette.createInputField();
        txtRegPassword = ThemePalette.createPasswordField();
        txtRegConfirmPassword = ThemePalette.createPasswordField();

        grid.add(ThemePalette.createFormLabel("Full Name *"));
        grid.add(txtRegFullName);
        grid.add(ThemePalette.createFormLabel("Student ID *"));
        grid.add(txtRegStudentId);
        grid.add(ThemePalette.createFormLabel("Department *"));
        grid.add(txtRegDepartment);
        grid.add(ThemePalette.createFormLabel("Program (e.g. BSc CSE)"));
        grid.add(txtRegProgram);
        grid.add(ThemePalette.createFormLabel("Campus Email"));
        grid.add(txtRegEmail);
        grid.add(ThemePalette.createFormLabel("Username *"));
        grid.add(txtRegUsername);
        grid.add(ThemePalette.createFormLabel("Password *"));
        grid.add(txtRegPassword);
        grid.add(ThemePalette.createFormLabel("Confirm Password *"));
        grid.add(txtRegConfirmPassword);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBackground(ThemePalette.CARD_WHITE);

        lblRegisterError = new JLabel(" ");
        lblRegisterError.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));
        lblRegisterError.setForeground(ThemePalette.DANGER_RED);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(ThemePalette.CARD_WHITE);

        JButton btnBack = ThemePalette.createOutlineButton("Back to Sign In", ThemePalette.SECONDARY_SLATE);
        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showLoginCard();
            }
        });

        btnRegisterSubmit = ThemePalette.createActionButton("Register & Sign In", ThemePalette.SUCCESS_GREEN);
        btnRegisterSubmit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegistration();
            }
        });

        buttons.add(btnBack);
        buttons.add(btnRegisterSubmit);

        bottom.add(lblRegisterError, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void showLoginCard() {
        setInlineError(lblLoginError, null);
        cardLayout.show(rightCardsPanel, CARD_LOGIN);
        if (getRootPane() != null) {
            getRootPane().setDefaultButton(btnSignIn);
        }
    }

    private void showRegisterCard() {
        setInlineError(lblRegisterError, null);
        cardLayout.show(rightCardsPanel, CARD_REGISTER);
        if (getRootPane() != null) {
            getRootPane().setDefaultButton(btnRegisterSubmit);
        }
    }

    private void handleSignIn() {
        String username = txtLoginUsername.getText();
        String password = new String(txtLoginPassword.getPassword());

        try {
            UserAccount user = authManager.loginChecked(username, password);
            setInlineError(lblLoginError, null);
            activityLogger.log(user, "LOGIN", user.getFullName() + " signed in (" + user.getRoleLabel() + ").");
            launchMainApplication(user);
        } catch (InvalidInputException | AuthenticationException ex) {
            setInlineError(lblLoginError, ex.getMessage());
        } catch (Exception ex) {
            setInlineError(lblLoginError, "Unexpected login error: " + ex.getMessage());
        }
    }

    private void handleRegistration() {
        String fullName = txtRegFullName.getText();
        String studentId = txtRegStudentId.getText();
        String department = txtRegDepartment.getText();
        String program = txtRegProgram.getText();
        String email = txtRegEmail.getText();
        String username = txtRegUsername.getText();
        String password = new String(txtRegPassword.getPassword());
        String confirm = new String(txtRegConfirmPassword.getPassword());

        try {
            StudentUser created = authManager.registerStudentChecked(
                    fullName, studentId, department, program, email, username, password, confirm
            );
            setInlineError(lblRegisterError, null);
            activityLogger.log(created, "REGISTER",
                    "New student account registered: " + created.getFullName() + " (" + created.getUniversityId() + ").");
            launchMainApplication(created);
        } catch (InvalidInputException | DuplicateRecordException | DataStorageException ex) {
            setInlineError(lblRegisterError, ex.getMessage());
        } catch (Exception ex) {
            setInlineError(lblRegisterError, "Unexpected registration error: " + ex.getMessage());
        }
    }

    private void setInlineError(JLabel label, String message) {
        if (label == null) {
            return;
        }
        if (message == null || message.trim().isEmpty()) {
            label.setText(" ");
            label.setOpaque(false);
            label.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        } else {
            label.setText("  " + message.trim());
            label.setOpaque(true);
            label.setBackground(new Color(64, 20, 30));
            label.setForeground(new Color(252, 140, 140));
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(120, 40, 52)),
                    BorderFactory.createEmptyBorder(4, 6, 4, 6)
            ));
        }
    }

    private void launchMainApplication(UserAccount authenticatedUser) {
        CampusLostFoundGUI gui = new CampusLostFoundGUI(
                reportManager, authManager, claimManager, activityLogger,
                notificationManager, authenticatedUser
        );
        this.launchedGui = gui;
        gui.setVisible(true);
        dispose();
    }

    private void checkStartupErrors() {
        final String err = authManager.getLastErrorMessage();
        if (err != null && !err.isEmpty()) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            err,
                            "User Storage Warning",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            });
        }
    }

    public AuthManager getAuthManager() {
        return authManager;
    }

    public CampusLostFoundGUI getLaunchedGui() {
        return launchedGui;
    }
}
