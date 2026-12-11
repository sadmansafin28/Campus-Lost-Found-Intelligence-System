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
