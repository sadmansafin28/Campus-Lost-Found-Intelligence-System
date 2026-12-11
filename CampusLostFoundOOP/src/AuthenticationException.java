package campuslostfound;

/**
 * Checked exception thrown when login credentials are invalid or when the
 * signed-in user lacks authorization for a protected action.
 */
public class AuthenticationException extends CampusSystemException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super("AUTH_ERROR", message);
    }
}
