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
}
