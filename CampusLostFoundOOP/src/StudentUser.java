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

  








