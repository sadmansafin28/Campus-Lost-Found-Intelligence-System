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

     public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = safeTrim(designation);
    }

    public String getDeskLocation() {
        return deskLocation;
    }

    public void setDeskLocation(String deskLocation) {
        this.deskLocation = safeTrim(deskLocation);
    }

    /** Shows "STAFF-001" style IDs as "ADMIN-001" (stored ID is unchanged for report ownership). */
    @Override
    public String getDisplayId() {
        String id = getUniversityId();
        if (id != null && id.toUpperCase().startsWith("STAFF-")) {
            return "ADMIN-" + id.substring(6);
        }
        return id;
    }

    @Override
    public String getRoleLabel() {
        return "ADMIN";
    }

    @Override
    public String getRoleDisplayName() {
        return "Admin";
    }

    @Override
    public boolean hasAdminPrivileges() {
        return true;
    }

     @Override
    public String getProfileDetailsText() {
        String emailDisplay = getEmail().isEmpty() ? "Not provided" : getEmail();
        return "Account Role   : " + getRoleDisplayName() + "\n"
                + "Username       : " + getUsername() + "\n"
                + "Full Name      : " + getFullName() + "\n"
                + "Admin ID       : " + getDisplayId() + "\n"
                + "Department     : " + getDepartment() + "\n"
                + "Designation    : " + designation + "\n"
                + "Desk Location  : " + deskLocation + "\n"
                + "Email          : " + emailDisplay + "\n"
                + "Member Since   : " + getCreatedDate() + "\n"
                + "Permissions    : Full access (resolve/delete any report, approve/reject claims, manage logs)";
    }
}


   
