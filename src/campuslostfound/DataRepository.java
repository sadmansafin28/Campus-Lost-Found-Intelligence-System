package campuslostfound;

/**
 * Common persistence contract implemented by data manager classes.
 * Demonstrates Polymorphism via Interfaces across ReportManager, AuthManager,
 * ClaimManager, ActivityLogger, and NotificationManager.
 */
public interface DataRepository {

    /**
     * Persists repository state to local storage.
     *
     * @return true if saved successfully
     */
    boolean saveData();

    /**
     * Loads repository state from local storage.
     *
     * @return true if loaded cleanly or storage does not exist yet
     */
    boolean loadData();

    /**
     * Returns the storage file path managed by this repository.
     */
    String getDataFilePath();

    /**
     * Returns the latest human-readable error message, or null if none.
     */
    String getLastErrorMessage();
}
