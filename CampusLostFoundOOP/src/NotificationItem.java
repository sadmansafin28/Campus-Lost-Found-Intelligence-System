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
