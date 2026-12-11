package campuslostfound;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single system audit log event recording user or system actions.
 */
public class ActivityLogEntry implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String timestamp;
    private String actorUsername;
    private String actorRole;
    private String actionType;
    private String summary;

    public ActivityLogEntry() {
        this("system", "SYSTEM", "INFO", "");
    }

    public ActivityLogEntry(String actorUsername, String actorRole, String actionType, String summary) {
        this.timestamp = LocalDateTime.now().format(TS_FORMAT);
        this.actorUsername = actorUsername == null ? "system" : actorUsername.trim();
        this.actorRole = actorRole == null ? "SYSTEM" : actorRole.trim();
        this.actionType = actionType == null ? "EVENT" : actionType.trim().toUpperCase();
        this.summary = summary == null ? "" : summary.trim();
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getActorUsername() {
        return actorUsername;
    }

    public String getActorRole() {
        return actorRole;
    }

    public String getActionType() {
        return actionType;
    }

    public String getSummary() {
        return summary;
    }

    public String toDisplayLine() {
        return "[" + timestamp + "] [" + actorRole + "] " + actorUsername + " - " + actionType + ": " + summary;
    }

    @Override
    public String toString() {
        return toDisplayLine();
    }
}
