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
