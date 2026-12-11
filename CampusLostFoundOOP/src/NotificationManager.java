package campuslostfound;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Manages in-app smart match alerts and claim workflow notifications
 * persisted to "campus_notifications.dat".
 */
public class NotificationManager implements DataRepository {

    public static final String DEFAULT_NOTIFICATIONS_FILE = "campus_notifications.dat";
    private static final int MAX_NOTIFICATIONS = 200;

    private ArrayList<NotificationItem> notifications;
    private String dataFilePath;
    private String lastErrorMessage;

    public NotificationManager() {
        this(DEFAULT_NOTIFICATIONS_FILE);
    }

    public NotificationManager(String dataFilePath) {
        this.notifications = new ArrayList<NotificationItem>();
        this.dataFilePath = (dataFilePath == null || dataFilePath.trim().isEmpty())
                ? DEFAULT_NOTIFICATIONS_FILE
                : dataFilePath.trim();
        this.lastErrorMessage = null;
        loadData();
    }
      public String generateUniqueNotificationId() {
        int maxNumber = 1000;
        for (int i = 0; i < notifications.size(); i++) {
            String existingId = notifications.get(i).getNotificationId();
            if (existingId != null && existingId.toUpperCase().startsWith("NTF-")) {
                try {
                    int parsed = Integer.parseInt(existingId.substring(4));
                    if (parsed > maxNumber) {
                        maxNumber = parsed;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore non-numeric IDs
                }
            }
        }
        return "NTF-" + (maxNumber + 1);
    }

    /**
     * Creates match alert notifications for reporters when a new report matches existing active reports.
     *
     * @return Number of notifications created
     */
    public int notifyMatchCandidates(ItemReport newReport, ArrayList<MatchResult> matches, AuthManager authManager) {
        if (newReport == null || matches == null || matches.isEmpty()) {
            return 0;
        }
        int createdCount = 0;
        for (int i = 0; i < matches.size(); i++) {
            MatchResult mr = matches.get(i);
            ItemReport opposite = "LOST".equalsIgnoreCase(newReport.getTypeLabel())
                    ? mr.getFoundReport()
                    : mr.getLostReport();
            if (opposite == null) {
                continue;
            }
