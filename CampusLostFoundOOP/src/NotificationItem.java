package campuslostfound;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


/**
 * Represents an in-app notification alert (e.g., potential item match or claim status update).
 */
    public class NotificationItem implements Serializable, Comparable<NotificationItem> {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    public static final String CAT_MATCH = "MATCH_ALERT";
    public static final String CAT_CLAIM = "CLAIM_ALERT";
    public static final String CAT_SYSTEM = "SYSTEM";

    private String notificationId;
    private String recipientKey;
    private String category;
    private String title;
    private String message;
    private String relatedReportId;
    private String createdAt;
    private boolean read;
        
    public NotificationItem() {
    this("", "ALL", CAT_SYSTEM, "", "", "");
    }
        
    public NotificationItem(String notificationId, String recipientKey, String category,
                            String title, String message, String relatedReportId) {
        this.notificationId = safeTrim(notificationId);
        this.recipientKey = safeTrim(recipientKey).isEmpty() ? "ALL" : safeTrim(recipientKey);
        this.category = safeTrim(category).isEmpty() ? CAT_SYSTEM : safeTrim(category).toUpperCase();
        this.title = safeTrim(title);
        this.message = safeTrim(message);
        this.relatedReportId = safeTrim(relatedReportId);
        this.createdAt = LocalDateTime.now().format(TS_FORMAT);
        this.read = false;
    }
        private static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    public String getNotificationId() {
        return notificationId;
    }
        public String getRecipientKey() {
        return recipientKey;
    }

    public String getCategory() {
        return category;
    }
        public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }
        public String getRelatedReportId() {
        return relatedReportId;
    }

    public String getCreatedAt() {
        return createdAt;
    }
        public boolean isRead() {
        return read;
    }
        @Override
    public int compareTo(NotificationItem other) {
        if (other == null) {
            return -1;
        }
        if (!this.read && other.read) {
            return -1;
        }
        if (this.read && !other.read) {
            return 1;
        }
        return other.notificationId.compareToIgnoreCase(this.notificationId);
    }

    public void setRead(boolean read) {
        this.read = read;
    }
   public String getReadStatusLabel() {
        return read ? "Read" : "Unread";
    }
            @Override
    public String toString() {
        return "[" + getReadStatusLabel() + "] " + title + " - " + message;
    }
}
