package campuslostfound;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.SwingUtilities;

/**
 * Left-aligned layout that places components in a row and wraps to the next row when
 * the container is too narrow. Unlike FlowLayout it adds NO gap at the outer edges
 * (gaps appear only between components) and it reports the correct wrapped height,
 * so the first component lines up exactly with neighbouring labels.
 */
public class WrapRowLayout implements LayoutManager {

    private final int hgap;
    private final int vgap;
    private final boolean stretch;
    private int lastPrefRows = 1;

    public WrapRowLayout(int hgap, int vgap) {
        this(hgap, vgap, false);
    }

    /**
     * @param stretch when true, each row's components grow in proportion to their natural
     *                width so the row always fills the full available width.
     */
    public WrapRowLayout(int hgap, int vgap, boolean stretch) {
        this.hgap = hgap;
        this.vgap = vgap;
        this.stretch = stretch;
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int avail = parent.getWidth() - in.left - in.right;
            int[] r = measure(parent, avail > 0 ? avail : Integer.MAX_VALUE);
            lastPrefRows = r[2];
            int maxRowW = r[0];
            return new Dimension(in.left + in.right + maxRowW, in.top + in.bottom + r[1]);
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int widest = 0;
            int maxH = 0;
            for (Component c : parent.getComponents()) {
                if (c.isVisible()) {
                    Dimension d = c.getPreferredSize();
                    widest = Math.max(widest, d.width);
                    maxH = Math.max(maxH, d.height);
                }
            }
            return new Dimension(in.left + in.right + widest, in.top + in.bottom + maxH);
        }
    }

    @Override
    public void layoutContainer(Container parent) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int avail = parent.getWidth() - in.left - in.right;
            java.util.ArrayList<Component> row = new java.util.ArrayList<Component>();
            int rowW = 0;
            int y = in.top;
            int rows = 0;
            for (Component c : parent.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                int w = c.getPreferredSize().width;
                if (!row.isEmpty() && rowW + hgap + w > avail) {
                    y += placeRow(row, in.left, y, avail) + vgap;
                    rows++;
                    row.clear();
                    rowW = 0;
                }
                rowW += (row.isEmpty() ? 0 : hgap) + w;
                row.add(c);
            }
            if (!row.isEmpty()) {
                placeRow(row, in.left, y, avail);
                rows++;
            }
            rows = Math.max(rows, 1);
            if (rows != lastPrefRows) {
                // Width changed enough to wrap differently: ask ancestors to re-measure
                lastPrefRows = rows;
                final Container p = parent;
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        p.revalidate();
                    }
                });
            }
        }
    }

    /** Places one row starting at (x, y); returns the row height. */
    private int placeRow(java.util.List<Component> row, int x, int y, int avail) {
        int sumW = 0;
        int rowH = 0;
        for (Component c : row) {
            Dimension d = c.getPreferredSize();
            sumW += d.width;
            rowH = Math.max(rowH, d.height);
        }
        int extra = stretch ? Math.max(0, avail - sumW - hgap * (row.size() - 1)) : 0;
        int given = 0;
        int cx = x;
        for (int i = 0; i < row.size(); i++) {
            Component c = row.get(i);
            Dimension d = c.getPreferredSize();
            int add;
            if (!stretch || sumW == 0) {
                add = 0;
            } else if (i == row.size() - 1) {
                add = extra - given; // last one absorbs rounding so the row ends flush
            } else {
                add = (int) Math.round((double) extra * d.width / sumW);
                given += add;
            }
            c.setBounds(cx, y, d.width + add, d.height);
            cx += d.width + add + hgap;
        }
        return rowH;
    }

    /** Returns {widestRow, totalHeight, rowCount} for the given available width. */
    private int[] measure(Container parent, int avail) {
        int x = 0;
        int widest = 0;
        int rowH = 0;
        int total = 0;
        int rows = 1;
        boolean any = false;
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            any = true;
            Dimension d = c.getPreferredSize();
            if (x > 0 && x + d.width > avail) {
                widest = Math.max(widest, x - hgap);
                total += rowH + vgap;
                rowH = 0;
                x = 0;
                rows++;
            }
            x += d.width + hgap;
            rowH = Math.max(rowH, d.height);
        }
        if (any) {
            widest = Math.max(widest, x - hgap);
            total += rowH;
        }
        return new int[] { widest, total, rows };
    }
}
