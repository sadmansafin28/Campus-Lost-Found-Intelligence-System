package campuslostfound;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Custom JTable cell renderer adding subtle zebra striping, comfortable cell padding,
 * and rounded pill badges for status, report type, role, and match percentage cells.
 */
public class BadgeCellRenderer extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private static final Color ROW_ALT = new Color(26, 20, 40);
    private static final Color ROW_SELECTED = new Color(62, 36, 104);

    private boolean drawPill = false;
    private Color pillBg = Color.LIGHT_GRAY;
    private Color pillFg = Color.WHITE;
    private Color rowBg = ThemePalette.CARD_WHITE;
    private String pillText = "";

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        String text = value == null ? "" : value.toString().trim();
        this.rowBg = isSelected ? ROW_SELECTED : (row % 2 == 0 ? ThemePalette.CARD_WHITE : ROW_ALT);
        setBackground(this.rowBg);
        setForeground(ThemePalette.TEXT_DARK);
        setFont(ThemePalette.FONT_BODY);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        setHorizontalAlignment(SwingConstants.LEFT);

        this.drawPill = false;
        this.pillText = text;

        if ("LOST".equalsIgnoreCase(text)) {
            setPillStyle(new Color(72, 48, 14), new Color(252, 190, 90));
        } else if ("FOUND".equalsIgnoreCase(text)) {
            setPillStyle(new Color(14, 62, 46), new Color(80, 220, 160));
        } else if ("Active".equalsIgnoreCase(text)) {
            setPillStyle(new Color(58, 32, 100), new Color(196, 150, 255));
        } else if ("Resolved".equalsIgnoreCase(text) || "Approved".equalsIgnoreCase(text)) {
            setPillStyle(new Color(18, 64, 38), new Color(90, 220, 130));
        } else if ("Pending".equalsIgnoreCase(text)) {
            setPillStyle(new Color(72, 48, 14), new Color(252, 190, 90));
        } else if ("Rejected".equalsIgnoreCase(text)) {
            setPillStyle(new Color(80, 24, 30), new Color(252, 130, 130));
        } else if ("ADMIN".equalsIgnoreCase(text)) {
            setPillStyle(new Color(70, 30, 110), new Color(216, 180, 254));
        } else if ("STUDENT".equalsIgnoreCase(text)) {
            setPillStyle(new Color(48, 36, 100), new Color(180, 160, 255));
        } else if ("Unread".equalsIgnoreCase(text) || "MATCH_ALERT".equalsIgnoreCase(text)) {
            setPillStyle(new Color(58, 32, 100), new Color(196, 150, 255));
        } else if ("Read".equalsIgnoreCase(text)) {
            setPillStyle(new Color(44, 36, 62), new Color(190, 178, 215));
        } else if ("CLAIM_ALERT".equalsIgnoreCase(text)) {
            setPillStyle(new Color(48, 36, 100), new Color(180, 160, 255));
        } else if (text.endsWith("%")) {
            try {
                double pct = Double.parseDouble(text.substring(0, text.length() - 1).trim());
                if (pct >= 80.0) {
                    setPillStyle(new Color(18, 64, 38), new Color(90, 220, 130));
                } else if (pct >= 65.0) {
                    setPillStyle(new Color(58, 32, 100), new Color(196, 150, 255));
                } else {
                    setPillStyle(new Color(72, 48, 14), new Color(252, 190, 90));
                }
            } catch (NumberFormatException ignored) {
                // Keep regular text rendering
            }
        }

        return this;
    }

    private void setPillStyle(Color bg, Color fg) {
        this.drawPill = true;
        this.pillBg = bg;
        this.pillFg = fg;
    }
}