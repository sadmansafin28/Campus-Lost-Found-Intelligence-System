package campuslostfound;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Records and persists system audit activity events in "campus_activity.dat".
 */
public class ActivityLogger implements DataRepository {

    public static final String DEFAULT_ACTIVITY_FILE = "campus_activity.dat";
    private static final int MAX_LOG_ENTRIES = 250;

    private ArrayList<ActivityLogEntry> entries;
    private String dataFilePath;
    private String lastErrorMessage;

    public ActivityLogger() {
        this(DEFAULT_ACTIVITY_FILE);
    }

    public ActivityLogger(String dataFilePath) {
        this.entries = new ArrayList<ActivityLogEntry>();
        this.dataFilePath = (dataFilePath == null || dataFilePath.trim().isEmpty())
                ? DEFAULT_ACTIVITY_FILE
                : dataFilePath.trim();
        this.lastErrorMessage = null;
        loadLogs();
    }

    public void log(UserAccount actor, String actionType, String summary) {
        String username = (actor == null) ? "system" : actor.getUsername();
        String role = (actor == null) ? "SYSTEM" : actor.getRoleLabel();
        addEntry(new ActivityLogEntry(username, role, actionType, summary));
    }

    public void logSystem(String actionType, String summary) {
        addEntry(new ActivityLogEntry("system", "SYSTEM", actionType, summary));
    }

    private void addEntry(ActivityLogEntry entry) {
        entries.add(0, entry);
        while (entries.size() > MAX_LOG_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
        saveLogs();
    }

    public ArrayList<ActivityLogEntry> getAllEntries() {
        return new ArrayList<ActivityLogEntry>(entries);
    }

    public ArrayList<ActivityLogEntry> getRecentEntries(int limit) {
        ArrayList<ActivityLogEntry> result = new ArrayList<ActivityLogEntry>();
        int count = Math.min(Math.max(limit, 0), entries.size());
        for (int i = 0; i < count; i++) {
            result.add(entries.get(i));
        }
        return result;
    }

    public ArrayList<ActivityLogEntry> filterEntries(String actionFilter) {
        if (actionFilter == null || actionFilter.trim().isEmpty()
                || "ALL".equalsIgnoreCase(actionFilter.trim())) {
            return getAllEntries();
        }
        String target = actionFilter.trim().toUpperCase();
        ArrayList<ActivityLogEntry> filtered = new ArrayList<ActivityLogEntry>();
        for (int i = 0; i < entries.size(); i++) {
            ActivityLogEntry entry = entries.get(i);
            if (entry.getActionType().toUpperCase().contains(target)) {
                filtered.add(entry);
            }
        }
        return filtered;
    }
