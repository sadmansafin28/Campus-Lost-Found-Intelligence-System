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

     // -------------------------------------------------------------------- body

    private JComponent buildBody(Map<String, String> fields) {
        JPanel body = new JPanel();
        body.setBackground(ThemePalette.CARD_WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(20, BODY_PAD, 18, BODY_PAD));

        body.add(sectionTitle("ACCOUNT DETAILS"));
        body.add(javax.swing.Box.createVerticalStrut(10));

        // Everything except what the banner / permissions section already shows
        List<String[]> cards = new ArrayList<String[]>();
        String[] emailCard = null;
        for (Map.Entry<String, String> e : fields.entrySet()) {
            String key = e.getKey();
            if (key.equals("Account Role") || key.equals("Full Name") || key.equals("Permissions")) {
                continue;
            }
            if (key.equals("Email")) {
                emailCard = new String[] { key, e.getValue() };
            } else {
                cards.add(new String[] { key, e.getValue() });
            }
        }

        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.setOpaque(false);
        for (String[] c : cards) {
            grid.add(fieldCard(c[0], c[1]));
        }
        grid.setAlignmentX(LEFT_ALIGNMENT);
        body.add(grid);

        if (emailCard != null) {
            body.add(javax.swing.Box.createVerticalStrut(10));
            JComponent email = fieldCard(emailCard[0], emailCard[1]);
            email.setAlignmentX(LEFT_ALIGNMENT);
            email.setMaximumSize(new Dimension(Integer.MAX_VALUE, email.getPreferredSize().height));
            body.add(email);
        }

        String perms = fields.get("Permissions");
        if (perms != null && !perms.isEmpty()) {
            body.add(javax.swing.Box.createVerticalStrut(20));
            body.add(sectionTitle("ACCESS & PERMISSIONS"));
            body.add(javax.swing.Box.createVerticalStrut(10));

            int chipsWidth = DIALOG_WIDTH - 2 * BODY_PAD;
            JPanel chips = new JPanel(new WrapRowLayout(8, 8));
            chips.setOpaque(false);
            for (String p : splitPermissions(perms)) {
                chips.add(new PermissionChip(p));
            }
            // Fixed dialog width, so the wrapped height can be measured up front
            chips.setSize(chipsWidth, 10);
            int chipsHeight = chips.getLayout().preferredLayoutSize(chips).height;
            chips.setPreferredSize(new Dimension(chipsWidth, chipsHeight));
            chips.setMaximumSize(new Dimension(chipsWidth, chipsHeight));
            chips.setAlignmentX(LEFT_ALIGNMENT);
            body.add(chips);
        }

        body.setPreferredSize(new Dimension(DIALOG_WIDTH, body.getPreferredSize().height));
        return body;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(ThemePalette.UI_FONT_FAMILY, Font.BOLD, 11));
        l.setForeground(ThemePalette.TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JComponent fieldCard(String label, String value) {
        JPanel card = ThemePalette.createRoundedCardPanel(new BorderLayout(0, 3), 10,
                ThemePalette.SUBTLE_SURFACE, ThemePalette.BORDER_LIGHT, 9, 13);
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(new Font(ThemePalette.UI_FONT_FAMILY, Font.BOLD, 10));
        l.setForeground(ThemePalette.TEXT_MUTED);
        JLabel v = new JLabel(value == null || value.isEmpty() ? "-" : value);
        v.setFont(new Font(ThemePalette.UI_FONT_FAMILY, Font.PLAIN, 14));
        v.setForeground(ThemePalette.TEXT_DARK);
        v.setToolTipText(value);
        card.add(l, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }

    // ------------------------------------------------------------------ footer

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(ThemePalette.BORDER_LIGHT);
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        footer.setBackground(ThemePalette.CARD_WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(14, BODY_PAD - 10, 14, BODY_PAD - 10));

        JButton btnClose = ThemePalette.createGhostButton("Close");
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        JButton btnPwd = ThemePalette.createActionButton("Change Password", ThemePalette.PRIMARY_BLUE);
        btnPwd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                if (onChangePassword != null) {
                    onChangePassword.run();
                }
            }
        });
        footer.add(btnClose);
        footer.add(btnPwd);
        getRootPane().setDefaultButton(btnPwd);
        return footer;
    }

    // ----------------------------------------------------------------- parsing

    private static Map<String, String> parseFields(String text) {
        Map<String, String> map = new LinkedHashMap<String, String>();
        if (text == null) {
            return map;
        }
        for (String line : text.split("\\r?\\n")) {
            int idx = line.indexOf(':');
            if (idx <= 0) {
                continue;
            }
            map.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
        }
        return map;
    }

    private static String firstMatch(Map<String, String> fields, String keyEnding) {
        for (Map.Entry<String, String> e : fields.entrySet()) {
            if (e.getKey().endsWith(keyEnding)) {
                return e.getValue();
            }
        }
        return "";
    }

    /** "Full access (resolve/delete any report, manage logs)" -> chips; plain lists split on commas. */
    private static List<String> splitPermissions(String raw) {
        List<String> out = new ArrayList<String>();
        int open = raw.indexOf('(');
        int close = raw.lastIndexOf(')');
        if (open > 0 && close > open) {
            out.add(capitalize(raw.substring(0, open).trim()));
            for (String part : raw.substring(open + 1, close).split(",")) {
                if (!part.trim().isEmpty()) {
                    out.add(capitalize(part.trim()));
                }
            }
        } else {
            for (String part : raw.split(",")) {
                if (!part.trim().isEmpty()) {
                    out.add(capitalize(part.trim()));
                }
            }
        }
        return out;
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ------------------------------------------------------------- small views

    /** Rounded role badge shown under the user's name. */
    private static class RolePill extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String text;
        private final Color accent;
        private final Font font = new Font(ThemePalette.UI_FONT_FAMILY, Font.BOLD, 11);

        RolePill(String text, Color accent) {
            this.text = text.toUpperCase();
            this.accent = accent;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(font);
            return new Dimension(fm.stringWidth(text) + 28, 24);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 50));
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, h, h));
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 150));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, h, h));
            g2.setFont(font);
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (w - fm.stringWidth(text)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** One permission shown as a pill with a leading dot. */
    private static class PermissionChip extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String text;
        private final Font font = new Font(ThemePalette.UI_FONT_FAMILY, Font.PLAIN, 12);

        PermissionChip(String text) {
            this.text = text;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(font);
            return new Dimension(fm.stringWidth(text) + 40, 30);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(ThemePalette.SIDEBAR_ACTIVE_BG);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, h, h));
            g2.setColor(new Color(147, 51, 234, 120));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, h, h));
            g2.setColor(ThemePalette.SUCCESS_GREEN);
            g2.fillOval(13, h / 2 - 3, 7, 7);
            g2.setFont(font);
            g2.setColor(new Color(232, 224, 248));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 27, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}

