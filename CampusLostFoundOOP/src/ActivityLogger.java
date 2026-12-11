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

     public void clearLogsChecked(UserAccount actor)
            throws AuthenticationException, DataStorageException {
        this.lastErrorMessage = null;
        if (actor == null || !actor.hasAdminPrivileges()) {
            throw new AuthenticationException("Only Admin accounts can clear audit logs.");
        }
        entries.clear();
        entries.add(new ActivityLogEntry(actor.getUsername(), actor.getRoleLabel(),
                "LOG_CLEARED", "Previous audit log entries cleared by administrator."));
        saveLogsChecked();
    }

    public boolean clearLogs(UserAccount actor) {
        try {
            clearLogsChecked(actor);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    public int getEntryCount() {
        return entries.size();
    }

    public void saveLogsChecked() throws DataStorageException {
        File file = new File(dataFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(entries);
        } catch (IOException | SecurityException ex) {
            throw new DataStorageException("Failed to save activity logs: " + ex.getMessage(), ex);
        }
    }

    public boolean saveLogs() {
        try {
            saveLogsChecked();
            return true;
        } catch (DataStorageException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public boolean loadLogs() {
        this.lastErrorMessage = null;
        File file = new File(dataFilePath);
        if (!file.exists()) {
            this.entries = new ArrayList<ActivityLogEntry>();
            return true;
        }
        if (file.length() == 0) {
            this.entries = new ArrayList<ActivityLogEntry>();
            this.lastErrorMessage = "Activity log file is empty or corrupted.";
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (!(obj instanceof ArrayList<?>)) {
                this.entries = new ArrayList<ActivityLogEntry>();
                return false;
            }
            ArrayList<?> raw = (ArrayList<?>) obj;
            ArrayList<ActivityLogEntry> loaded = new ArrayList<ActivityLogEntry>();
            for (int i = 0; i < raw.size(); i++) {
                Object elem = raw.get(i);
                if (elem instanceof ActivityLogEntry) {
                    loaded.add((ActivityLogEntry) elem);
                } else {
                    throw new ClassCastException("Invalid log entry object.");
                }
            }
            this.entries = loaded;
            return true;
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            this.entries = new ArrayList<ActivityLogEntry>();
            this.lastErrorMessage = "Could not load activity log: " + ex.getMessage();
            return false;
        }
    }

    @Override
    public boolean saveData() {
        return saveLogs();
    }
    @Override
    public boolean loadData() {
        return loadLogs();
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
        

