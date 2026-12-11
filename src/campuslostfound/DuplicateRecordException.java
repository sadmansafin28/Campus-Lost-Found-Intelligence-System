package campuslostfound;

/**
 * Checked exception thrown when attempting to create a duplicate report ID,
 * duplicate user account, or duplicate active ownership claim.
 */
public class DuplicateRecordException extends CampusSystemException {

    private static final long serialVersionUID = 1L;

    public DuplicateRecordException(String message) {
        super("DUPLICATE_RECORD", message);
    }
}
