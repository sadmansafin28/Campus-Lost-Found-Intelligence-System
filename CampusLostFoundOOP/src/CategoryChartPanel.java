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
