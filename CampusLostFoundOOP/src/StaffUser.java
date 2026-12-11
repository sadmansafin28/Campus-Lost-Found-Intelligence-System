package campuslostfound;

/**
 * Represents a Campus Lost & Found Desk coordinator / administrator account.
 *
 * Demonstrates:
 * - Inheritance: Extends the abstract UserAccount class.
 * - Polymorphism: Overrides privileges to grant full administrative actions.
 */
public class StaffUser extends UserAccount {

    private static final long serialVersionUID = 1L;

    private String designation;
    private String deskLocation;

    /**
     * Default constructor.
     */
    public StaffUser() {
        super();
        this.designation = "Lost & Found Coordinator";
        this.deskLocation = "Admin Building, Room 104";
    }

    /**
     * Convenience constructor chaining to full constructor with default desk location.
     */
    public StaffUser(String username, String passwordHash, String fullName,
                     String staffId, String email, String department,
                     String designation) {
        this(username, passwordHash, fullName, staffId, email, department,
                designation, "Admin Building, Room 104");
    }

    /**
     * Full constructor initializing staff/admin account fields.
     */
    public StaffUser(String username, String passwordHash, String fullName,
                     String staffId, String email, String department,
                     String designation, String deskLocation) {
        super(username, passwordHash, fullName, staffId, email, department);
        this.designation = safeTrim(designation).isEmpty()
                ? "Lost & Found Coordinator"
                : safeTrim(designation);
        this.deskLocation = safeTrim(deskLocation).isEmpty()
                ? "Admin Building, Room 104"
                : safeTrim(deskLocation);
    }
