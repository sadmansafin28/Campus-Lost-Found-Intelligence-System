package campuslostfound;

/**
 * Represents a regular campus student account in the Lost & Found system.
 *
 * Demonstrates:
 * - Inheritance: Extends the abstract UserAccount class.
 * - Constructor chaining: Uses this(...) and super(...).
 * - Polymorphism: Overrides role labels, privilege checks, and profile summary.
 */
public class StudentUser extends UserAccount {

    private static final long serialVersionUID = 1L;

    private String program;
    private String batchYear;

    /**
     * Default constructor.
     */
    public StudentUser() {
        super();
        this.program = "Undergraduate";
        this.batchYear = "2026";
    }

 /**
     * Convenience constructor chaining to full constructor with default batch year.
     */
    public StudentUser(String username, String passwordHash, String fullName,
                       String studentId, String email, String department,
                       String program) {
        this(username, passwordHash, fullName, studentId, email, department,
                program, "2026");
    }

     /**
     * Full constructor initializing student-specific details.
     */
    public StudentUser(String username, String passwordHash, String fullName,
                       String studentId, String email, String department,
                       String program, String batchYear) {
        super(username, passwordHash, fullName, studentId, email, department);
        this.program = safeTrim(program).isEmpty() ? "Undergraduate" : safeTrim(program);
        this.batchYear = safeTrim(batchYear).isEmpty() ? "2026" : safeTrim(batchYear);
    }

   public String getProgram() {
       return program;
   }
    
    public void setProgram(String program) {
        thie.program = safeTrim(program);
            }
  
    public String getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(String batchYear) {
        this.batchYear = safeTrim(batchYear);
    }

    @Override
    public String getRoleLabel() {
        return "STUDENT";
    }

    @Override
    public String getRoleDisplayName() {
        return "Student";
    }

    @Override
    public boolean hasAdminPrivileges() {
        return false;
    }

     @Override
    public String getProfileDetailsText() {
        String emailDisplay = getEmail().isEmpty() ? "Not provided" : getEmail();
        return "Account Role   : " + getRoleDisplayName() + "\n"
                + "Username       : " + getUsername() + "\n"
                + "Full Name      : " + getFullName() + "\n"
                + "Student ID     : " + getUniversityId() + "\n"
                + "Department     : " + getDepartment() + "\n"
                + "Program        : " + program + "\n"
                + "Batch / Year   : " + batchYear + "\n"
                + "Email          : " + emailDisplay + "\n"
                + "Member Since   : " + getCreatedDate() + "\n"
                + "Permissions    : Submit reports, search & match, submit ownership claims, resolve own reports";
    }
}







