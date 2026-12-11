package campuslostfound;

/**
 * Checked exception thrown when reading, writing, exporting, or deserializing
 * local files fails.
 */
public class DataStorageException extends CampusSystemException {

    private static final long serialVersionUID = 1L;

    public DataStorageException(String message) {
        super("STORAGE_ERROR", message);
    }

    public DataStorageException(String message, Throwable cause) {
        super("STORAGE_ERROR", message, cause);
    }
}
