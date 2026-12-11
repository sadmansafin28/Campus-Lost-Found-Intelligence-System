package campuslostfound;

/**
 * Base checked exception for all domain, authentication, validation, and storage
 * errors in the Campus Lost & Found Intelligent System.
 *
 * Demonstrates:
 * - Custom Exception Hierarchy: Base checked Exception with error code and cause chaining.
 */
public class CampusSystemException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public CampusSystemException(String message) {
        this("SYSTEM_ERROR", message);
    }

    public CampusSystemException(String errorCode, String message) {
        super(message);
        this.errorCode = (errorCode == null || errorCode.trim().isEmpty())
                ? "SYSTEM_ERROR"
                : errorCode.trim();
    }

    public CampusSystemException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode == null || errorCode.trim().isEmpty())
                ? "SYSTEM_ERROR"
                : errorCode.trim();
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getFormattedMessage() {
        return "[" + errorCode + "] " + getMessage();
    }
}
