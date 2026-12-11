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
                     // Notify the owner of the existing matching report
            String otherKey = resolveRecipientKey(opposite.getStudentId(), authManager);
            addNotification(
                    otherKey,
                    NotificationItem.CAT_MATCH,
                    "Potential Match (" + mr.getFormattedPercentage() + ")",
                    "Your report " + opposite.getReportId() + " (" + opposite.getItemName()
                    + ") matched with new " + newReport.getTypeLabel() + " report "
                    + newReport.getReportId() + " at " + newReport.getLocation() + ".",
                    opposite.getReportId()
            );
            createdCount++;

            // Notify the submitter of the new report as well
            String newKey = resolveRecipientKey(newReport.getStudentId(), authManager);
            if (!newKey.equalsIgnoreCase(otherKey)) {
                addNotification(
                        newKey,
                        NotificationItem.CAT_MATCH,
                        "Instant Match Found (" + mr.getFormattedPercentage() + ")",
                        "Your report " + newReport.getReportId() + " (" + newReport.getItemName()
                        + ") matched with " + opposite.getReportId() + " (" + opposite.getItemName() + ").",
                        newReport.getReportId()
                );
                createdCount++;
            }
        }
        return createdCount;
    }

    /**
     * Notifies Campus Desk coordinators (ADMIN) when a new claim is submitted.
     */
    public void notifyClaimSubmitted(ClaimRequest claim) {
        if (claim == null) {
            return;
        }
        addNotification(
                "ADMIN",
                NotificationItem.CAT_CLAIM,
                "New Ownership Claim: " + claim.getClaimId(),
                claim.getClaimantName() + " (" + claim.getClaimantStudentId()
                + ") submitted a claim for " + claim.getReportId() + " (" + claim.getItemName() + ").",
                claim.getReportId()
        );
    }

    /**
     * Notifies the claimant when Staff/Admin approves or rejects their claim.
     */
    public void notifyClaimReviewed(ClaimRequest claim) {
        if (claim == null) {
            return;
        }
        String key = claim.getClaimantUsername().isEmpty()
                ? claim.getClaimantStudentId()
                : claim.getClaimantUsername();
        addNotification(
                key,
                NotificationItem.CAT_CLAIM,
                "Claim " + claim.getClaimId() + " " + claim.getStatus(),
                "Your ownership claim for " + claim.getReportId() + " (" + claim.getItemName()
                + ") is now " + claim.getStatus() + ". Notes: " + claim.getReviewNotes(),
                claim.getReportId()
        );
    }
public NotificationItem addNotification(String recipientKey, String category,
                                            String title, String message, String relatedReportId) {
        NotificationItem item = new NotificationItem(
                generateUniqueNotificationId(),
                recipientKey,
                category,
                title,
                message,
                relatedReportId
        );
        notifications.add(0, item);
        while (notifications.size() > MAX_NOTIFICATIONS) {
            notifications.remove(notifications.size() - 1);
        }
        saveData();
        return item;
    }

    public ArrayList<NotificationItem> getNotificationsForUser(UserAccount user) {
        ArrayList<NotificationItem> list = new ArrayList<NotificationItem>();
        if (user == null) {
            return list;
        }
        for (int i = 0; i < notifications.size(); i++) {
            NotificationItem item = notifications.get(i);
            if (isRecipient(item, user)) {
                list.add(item);
            }
        }
        Collections.sort(list);
        return list;
    }

    public int getUnreadCountForUser(UserAccount user) {
        if (user == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < notifications.size(); i++) {
            NotificationItem item = notifications.get(i);
            if (!item.isRead() && isRecipient(item, user)) {
                count++;
            }
        }
        return count;
    }
    public boolean markAsRead(String notificationId) {
        if (notificationId == null || notificationId.trim().isEmpty()) {
            return false;
        }
        for (int i = 0; i < notifications.size(); i++) {
            NotificationItem item = notifications.get(i);
            if (item.getNotificationId().equalsIgnoreCase(notificationId.trim())) {
                item.setRead(true);
                saveData();
                return true;
            }
        }
        return false;
    }

    public void markAllAsRead(UserAccount user) {
        if (user == null) {
            return;
        }
        boolean changed = false;
        for (int i = 0; i < notifications.size(); i++) {
            NotificationItem item = notifications.get(i);
            if (!item.isRead() && isRecipient(item, user)) {
                item.setRead(true);
                changed = true;
            }
        }
        if (changed) {
            saveData();
        }
    }

    private boolean isRecipient(NotificationItem item, UserAccount user) {
        String key = item.getRecipientKey();
        if ("ALL".equalsIgnoreCase(key)) {
            return true;
        }
        if ("ADMIN".equalsIgnoreCase(key) && user.hasAdminPrivileges()) {
            return true;
        }
        if (!user.getUsername().isEmpty() && key.equalsIgnoreCase(user.getUsername())) {
            return true;
        }
        return !user.getUniversityId().isEmpty() && key.equalsIgnoreCase(user.getUniversityId());
    }
   private String resolveRecipientKey(String studentId, AuthManager authManager) {
        if (authManager != null && studentId != null && !studentId.trim().isEmpty()) {
            UserAccount found = authManager.findUserByUniversityId(studentId);
            if (found != null) {
                return found.getUsername();
            }
        }
        return (studentId == null || studentId.trim().isEmpty()) ? "ALL" : studentId.trim();
    }

    @Override
    public boolean saveData() {
        File file = new File(dataFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(notifications);
            return true;
        } catch (IOException ex) {
            this.lastErrorMessage = "Failed to save notifications: " + ex.getMessage();
            return false;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean loadData() {
        this.lastErrorMessage = null;
        File file = new File(dataFilePath);
        if (!file.exists()) {
            this.notifications = new ArrayList<NotificationItem>();
            return true;
        }
        if (file.length() == 0) {
            this.notifications = new ArrayList<NotificationItem>();
            this.lastErrorMessage = "Notifications file is empty or corrupted.";
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (!(obj instanceof ArrayList<?>)) {
                this.notifications = new ArrayList<NotificationItem>();
                return false;
            }
            ArrayList<?> raw = (ArrayList<?>) obj;
            ArrayList<NotificationItem> loaded = new ArrayList<NotificationItem>();
            for (int i = 0; i < raw.size(); i++) {
                Object elem = raw.get(i);
                if (elem instanceof NotificationItem) {
                    loaded.add((NotificationItem) elem);
                } else {
                    throw new ClassCastException("Invalid notification object.");
                }
            }
            this.notifications = loaded;
            return true;
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            this.notifications = new ArrayList<NotificationItem>();
            this.lastErrorMessage = "Could not load notifications: " + ex.getMessage();
            return false;
        }
    }
     @Override
    public String getDataFilePath() {
        return dataFilePath;
    }

    @Override
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }
}


