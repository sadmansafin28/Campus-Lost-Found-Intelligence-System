package campuslostfound;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Helper utility for storing, loading, scaling, and rendering placeholder thumbnails
 * for optional item photos attached to Lost and Found reports.
 */
public final class ItemImageHelper {

    public static final String DEFAULT_PHOTO_DIR = "item_photos";
    private static String lastErrorMessage = null;

    private ItemImageHelper() {
    }

    /**
     * Copies a selected image file into the photo storage directory and throws
     * checked exceptions when the image is invalid or unreadable.
     */
    public static String copyPhotoForReportChecked(File sourceFile, String reportId, File photoDir)
            throws InvalidInputException, DataStorageException {
        lastErrorMessage = null;
        if (sourceFile == null || !sourceFile.exists() || !sourceFile.isFile()) {
            throw new InvalidInputException("Selected image file does not exist.");
        }

        try {
            BufferedImage probed = ImageIO.read(sourceFile);
            if (probed == null) {
                throw new InvalidInputException(
                        "Selected file is not a supported image (use PNG, JPG, GIF, or BMP).");
            }
        } catch (IOException ex) {
            throw new DataStorageException("Could not read image file: " + ex.getMessage(), ex);
        }

        File targetDir = (photoDir == null) ? new File(DEFAULT_PHOTO_DIR) : photoDir;
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            throw new DataStorageException("Could not create photo storage directory.");
        }

        String ext = extractExtension(sourceFile.getName());
        String cleanId = (reportId == null || reportId.trim().isEmpty()) ? "ITEM" : reportId.trim();
        File destFile = new File(targetDir, cleanId + "." + ext);

        try {
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return destFile.getPath();
        } catch (IOException | SecurityException ex) {
            throw new DataStorageException("Failed to copy item photo: " + ex.getMessage(), ex);
        }
    }

    /**
     * Copies a selected image file into the local item_photos directory using the report ID.
     *
     * @param sourceFile User-selected image file
     * @param reportId   Unique report ID used for filename
     * @param photoDir   Target directory (defaults to item_photos if null)
     * @return Relative/saved file path on success, or null on failure
     */
    public static String copyPhotoForReport(File sourceFile, String reportId, File photoDir) {
        try {
            return copyPhotoForReportChecked(sourceFile, reportId, photoDir);
        } catch (CampusSystemException ex) {
            lastErrorMessage = ex.getMessage();
            return null;
        }
    }

    /**
     * Loads and scales an image from disk while preserving aspect ratio.
     */
    public static ImageIcon loadScaledIcon(String imagePath, int maxWidth, int maxHeight) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }
        File file = new File(imagePath.trim());
        if (!file.exists() || !file.isFile()) {
            return null;
        }
        try {
            BufferedImage img = ImageIO.read(file);
            if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) {
                return null;
            }
            double scale = Math.min(
                    (double) maxWidth / img.getWidth(),
                    (double) maxHeight / img.getHeight()
            );
            int targetW = Math.max(1, (int) Math.round(img.getWidth() * scale));
            int targetH = Math.max(1, (int) Math.round(img.getHeight() * scale));
            Image scaled = img.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (IOException ex) {
            return null;
        }
    }

    /**
     * Draws a clean vector placeholder thumbnail when no photo is attached.
     */
    public static ImageIcon createPlaceholderIcon(String title, String subtitle, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(ThemePalette.SUBTLE_SURFACE);
        g2.fillRoundRect(0, 0, width - 1, height - 1, 12, 12);

        g2.setColor(ThemePalette.BORDER_LIGHT);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, width - 1, height - 1, 12, 12);

        // Simple camera outline centered above text
        int camW = 36;
        int camH = 24;
        int camX = (width - camW) / 2;
        int camY = (height / 2) - 24;
        g2.setColor(new Color(126, 105, 170));
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawRoundRect(camX, camY, camW, camH, 6, 6);
        g2.drawOval(camX + 11, camY + 5, 14, 14);
        g2.drawRect(camX + 11, camY - 4, 14, 4);

        g2.setColor(ThemePalette.TEXT_DARK);
        g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));
        FontMetrics fm1 = g2.getFontMetrics();
        String t1 = (title == null || title.isEmpty()) ? "No Photo Attached" : title;
        g2.drawString(t1, Math.max(8, (width - fm1.stringWidth(t1)) / 2), camY + camH + 20);

        if (subtitle != null && !subtitle.isEmpty()) {
            g2.setColor(ThemePalette.TEXT_MUTED);
            g2.setFont(ThemePalette.FONT_SMALL);
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(subtitle, Math.max(8, (width - fm2.stringWidth(subtitle)) / 2), camY + camH + 36);
        }

        g2.dispose();
        return new ImageIcon(img);
    }

    private static String extractExtension(String filename) {
        if (filename != null) {
            int dot = filename.lastIndexOf('.');
            if (dot >= 0 && dot < filename.length() - 1) {
                String ext = filename.substring(dot + 1).toLowerCase().replaceAll("[^a-z0-9]", "");
                if (!ext.isEmpty()) {
                    return ext;
                }
            }
        }
        return "png";
    }

    public static String getLastErrorMessage() {
        return lastErrorMessage;
    }
}
