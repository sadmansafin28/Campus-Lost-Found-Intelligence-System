package campuslostfound;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Professional "My Profile" dialog: a banner with avatar, name and role badge, a grid of
 * account detail cards and a set of permission chips. Works for any UserAccount subclass
 * by reading the polymorphic getProfileDetailsText() ("Label : value" lines).
 */
public class ProfileDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final int DIALOG_WIDTH = 600;
    private static final int BODY_PAD = 22;
    private static final String DOT = "\u00B7";

    private final UserAccount user;
    private final Runnable onChangePassword;

    public ProfileDialog(Window owner, UserAccount user, Runnable onChangePassword) {
        super(owner, "My Profile", ModalityType.APPLICATION_MODAL);
        this.user = user;
        this.onChangePassword = onChangePassword;

        Map<String, String> fields = parseFields(user.getProfileDetailsText());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemePalette.CARD_WHITE);
        root.add(buildBanner(fields), BorderLayout.NORTH);
        root.add(buildBody(fields), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    // ------------------------------------------------------------------ banner

    private JComponent buildBanner(Map<String, String> fields) {
        JPanel banner = new JPanel(new BorderLayout(18, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(70, 32, 124), getWidth(), getHeight(), new Color(24, 17, 40)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(ThemePalette.BORDER_LIGHT);
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(20, BODY_PAD, 20, BODY_PAD));
        banner.setPreferredSize(new Dimension(DIALOG_WIDTH, 150));

        Color accent = user.hasAdminPrivileges() ? ThemePalette.INDIGO_ACCENT : ThemePalette.PRIMARY_BLUE;
        JPanel avatar = ThemePalette.createUserAvatarBadge(user.getFullName(), accent);
        avatar.setPreferredSize(new Dimension(76, 76));

        JLabel name = new JLabel(user.getFullName());
        name.setFont(new Font(ThemePalette.UI_FONT_FAMILY, Font.BOLD, 21));
        name.setForeground(Color.WHITE);

        RolePill pill = new RolePill(user.getRoleDisplayName(), accent);

        String idValue = firstMatch(fields, "ID");
        String dept = fields.containsKey("Department") ? fields.get("Department") : "";
        StringBuilder sub = new StringBuilder();
        if (!idValue.isEmpty()) {
            sub.append(idValue);
        }
        if (!dept.isEmpty()) {
            sub.append(sub.length() > 0 ? "  " + DOT + "  " : "").append(dept);
        }
        JLabel subtitle = new JLabel(sub.toString());
        subtitle.setFont(ThemePalette.FONT_BODY);
        subtitle.setForeground(new Color(205, 192, 232));

        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillRow.setOpaque(false);
        pillRow.add(pill);
        pillRow.setPreferredSize(new Dimension(pill.getPreferredSize().width, 24));
        pillRow.setMinimumSize(pillRow.getPreferredSize());
        pillRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        name.setAlignmentX(LEFT_ALIGNMENT);
        pillRow.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        text.add(name);
        text.add(javax.swing.Box.createVerticalStrut(8));
        text.add(pillRow);
        text.add(javax.swing.Box.createVerticalStrut(8));
        text.add(subtitle);

        JPanel textWrap = new JPanel(new BorderLayout());
        textWrap.setOpaque(false);
        textWrap.add(text, BorderLayout.CENTER);

        banner.add(avatar, BorderLayout.WEST);
        banner.add(textWrap, BorderLayout.CENTER);
        return banner;
    }
