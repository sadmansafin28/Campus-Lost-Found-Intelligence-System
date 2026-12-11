package campuslostfound;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Horizontal stacked bar chart showing Lost vs Found report counts per item category.
 * Clean, restrained styling: slim rounded bars with a soft shadow, a value axis with
 * light grid lines, colour-coded counts and a short one-time grow-in animation.
 */
public class CategoryChartPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final long GROW_MS = 650L;
    private static final long ROW_STAGGER_MS = 70L;

    private final LinkedHashMap<String, int[]> categoryCounts;
    private long animStart;
    private long animEnd;
    private Timer animTimer;

    public CategoryChartPanel() {
        this.categoryCounts = new LinkedHashMap<String, int[]>();
        setBackground(ThemePalette.CARD_WHITE);
        setPreferredSize(new Dimension(360, 220));
    }

    /**
     * Updates chart data. Map entries store int[]{lostCount, foundCount}.
     * The grow-in animation replays only when the numbers actually change.
     */
    public void setCategoryData(Map<String, int[]> data) {
        LinkedHashMap<String, int[]> next = new LinkedHashMap<String, int[]>();
        if (data != null) {
            for (Map.Entry<String, int[]> entry : data.entrySet()) {
                int[] counts = entry.getValue();
                if (counts != null && counts.length >= 2) {
                    next.put(entry.getKey(), new int[] { counts[0], counts[1] });
                }
            }
        }
        boolean changed = !sameData(categoryCounts, next);
        categoryCounts.clear();
        categoryCounts.putAll(next);
        if (changed) {
            startAnimation();
        }
        repaint();
    }

    private static boolean sameData(Map<String, int[]> a, Map<String, int[]> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (Map.Entry<String, int[]> e : a.entrySet()) {
            int[] other = b.get(e.getKey());
            if (other == null || !Arrays.equals(other, e.getValue())) {
                return false;
            }
        }
        return true;
    }

    // ---- short grow-in animation; the timer stops itself when finished ----

    private void startAnimation() {
        animStart = System.currentTimeMillis();
        animEnd = animStart + GROW_MS + ROW_STAGGER_MS * 8 + 60;
        if (animTimer == null) {
            animTimer = new Timer(16, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    repaint();
                    if (System.currentTimeMillis() > animEnd) {
                        animTimer.stop();
                    }
                }
            });
        }
        if (!animTimer.isRunning()) {
            animTimer.start();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!categoryCounts.isEmpty()) {
            startAnimation();
        }
    }

    @Override
    public void removeNotify() {
        if (animTimer != null) {
            animTimer.stop();
        }
        super.removeNotify();
    }

    // ---- painting ----

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int width = getWidth();
        int height = getHeight();
        long elapsed = System.currentTimeMillis() - animStart;

        drawLegend(g2, width);

        ArrayList<String> keys = new ArrayList<String>();
        int maxTotal = 1;
        for (Map.Entry<String, int[]> entry : categoryCounts.entrySet()) {
            int total = entry.getValue()[0] + entry.getValue()[1];
            if (total > 0) {
                keys.add(entry.getKey());
                if (total > maxTotal) {
                    maxTotal = total;
                }
            }
        }

        if (keys.isEmpty()) {
            g2.setColor(ThemePalette.TEXT_MUTED);
            g2.setFont(ThemePalette.FONT_BODY);
            String msg = "No reports yet. Submit a report or load demo data to view category breakdown.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, Math.max(12, (width - fm.stringWidth(msg)) / 2), height / 2);
            g2.dispose();
            return;
        }

        // Axis scale: pick a whole-number step so there are at most ~5 ticks
        int step = 1;
        while (maxTotal / step > 5) {
            step++;
        }
        int axisMax = ((maxTotal + step - 1) / step) * step;

        int maxBars = Math.min(keys.size(), 7);
        int topY = 40;
        int axisH = 22;
        int labelColWidth = 118;
        int countColWidth = 64;
        int barX = labelColWidth;
        int barAreaWidth = Math.max(60, width - labelColWidth - countColWidth - 20);
        int rowHeight = Math.max(28, (height - topY - axisH) / maxBars);
        int barHeight = Math.min(14, Math.max(10, rowHeight - 14));
        int plotBottom = topY + maxBars * rowHeight;

        // Grid lines + axis labels
        g2.setFont(ThemePalette.FONT_SMALL.deriveFont(10f));
        FontMetrics afm = g2.getFontMetrics();
        for (int v = 0; v <= axisMax; v += step) {
            int gx = barX + (int) Math.round((double) v / axisMax * barAreaWidth);
            g2.setColor(v == 0 ? new Color(88, 70, 128, 140) : new Color(88, 70, 128, 60));
            g2.drawLine(gx, topY - 6, gx, plotBottom);
            String t = String.valueOf(v);
            g2.setColor(new Color(130, 118, 158));
            g2.drawString(t, gx - afm.stringWidth(t) / 2, plotBottom + 14);
        }

        Color amber = ThemePalette.WARNING_AMBER;
        Color green = ThemePalette.SUCCESS_GREEN;

        for (int i = 0; i < maxBars; i++) {
            String cat = keys.get(i);
            int[] counts = categoryCounts.get(cat);
            int lost = counts[0];
            int found = counts[1];
            int total = lost + found;

            int rowY = topY + i * rowHeight;
            int barY = rowY + (rowHeight - barHeight) / 2;

            // Category label
            g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.PLAIN, 12f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(new Color(226, 220, 242));
            g2.drawString(truncate(cat, 16), 6, barY + (barHeight + fm.getAscent()) / 2 - 2);

            // Grow-in progress
            double p = (elapsed - i * ROW_STAGGER_MS) / (double) GROW_MS;
            p = Math.max(0.0, Math.min(1.0, p));
            double eased = 1.0 - Math.pow(1.0 - p, 3);

            int fullW = (int) Math.round((double) total / axisMax * barAreaWidth);
            int curW = (int) Math.round(fullW * eased);
            if (curW >= 2) {
                int lostW = (int) Math.round((double) lost / total * curW);
                drawBar(g2, barX, barY, curW, barHeight, lostW, lost > 0, found > 0 && curW - lostW > 0, amber, green);
            }

            // Colour-coded counts
            g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD, 11f));
            FontMetrics cfm = g2.getFontMetrics();
            int tx = barX + barAreaWidth + 14;
            int ty = barY + (barHeight + cfm.getAscent()) / 2 - 2;
            String l = String.valueOf(lost);
            String f = String.valueOf(found);
            g2.setColor(lost > 0 ? amber : new Color(110, 100, 135));
            g2.drawString(l, tx, ty);
            tx += cfm.stringWidth(l);
            g2.setColor(new Color(110, 100, 135));
            g2.drawString(" / ", tx, ty);
            tx += cfm.stringWidth(" / ");
            g2.setColor(found > 0 ? green : new Color(110, 100, 135));
            g2.drawString(f, tx, ty);
        }

        g2.dispose();
    }

    private void drawBar(Graphics2D g2, int x, int y, int w, int h, int lostW,
                         boolean hasLost, boolean hasFound, Color amber, Color green) {
        Shape oldClip = g2.getClip();
        int arc = h; // fully rounded ends
        int boundary = x + lostW;

        // Soft ambient shadow-glow, kept deliberately subtle
        for (int i = 4; i >= 1; i--) {
            int grow = i * 2;
            Color c = hasFound ? green : amber;
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 9));
            g2.fill(new RoundRectangle2D.Double(x - grow, y - grow + 2, w + grow * 2, h + grow * 2, arc + grow * 2, arc + grow * 2));
        }

        Shape pill = new RoundRectangle2D.Double(x, y, w, h, arc, arc);
        g2.setClip(pill);
        if (hasLost) {
            int sw = hasFound ? lostW : w;
            g2.setPaint(new GradientPaint(0, y, lighten(amber, 0.14f), 0, y + h, amber));
            g2.fillRect(x, y, sw, h);
        }
        if (hasFound) {
            int sx = hasLost ? boundary : x;
            g2.setPaint(new GradientPaint(0, y, lighten(green, 0.14f), 0, y + h, green));
            g2.fillRect(sx, y, x + w - sx, h);
        }
        // Thin divider between the two segments
        if (hasLost && hasFound) {
            g2.setColor(new Color(22, 17, 34, 200));
            g2.fillRect(boundary - 1, y, 2, h);
        }
        g2.setClip(oldClip);
    }

    private void drawLegend(Graphics2D g2, int width) {
        g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.PLAIN, 11f));
        FontMetrics fm = g2.getFontMetrics();
        int y = 16;
        int x = 6;
        g2.setColor(ThemePalette.WARNING_AMBER);
        g2.fill(new RoundRectangle2D.Double(x, y - 9, 10, 10, 4, 4));
        g2.setColor(new Color(200, 190, 224));
        g2.drawString("Lost", x + 16, y);
        x += 16 + fm.stringWidth("Lost") + 18;
        g2.setColor(ThemePalette.SUCCESS_GREEN);
        g2.fill(new RoundRectangle2D.Double(x, y - 9, 10, 10, 4, 4));
        g2.setColor(new Color(200, 190, 224));
        g2.drawString("Found", x + 16, y);
    }

    private static Color lighten(Color c, float t) {
        return new Color(
                Math.round(c.getRed() + (255 - c.getRed()) * t),
                Math.round(c.getGreen() + (255 - c.getGreen()) * t),
                Math.round(c.getBlue() + (255 - c.getBlue()) * t));
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 2) + "..";
    }
}
