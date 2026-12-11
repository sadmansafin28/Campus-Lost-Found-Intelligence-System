package campuslostfound;

/**
 * Checked exception thrown when user-supplied form fields, dates, passwords,
 * or parameters fail validation rules.
 */
public class InvalidInputException extends CampusSystemException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super("INVALID_INPUT", message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super("INVALID_INPUT", message, cause);
    }
}

