package campuslostfound;

/**
 * Represents a Lost Item report submitted by a student.
 *
 * Demonstrates:
 * - Inheritance: Extends the abstract ItemReport class.
 * - Constructors: Uses super() to call parent constructors and this() for chaining.
 * - Method Overriding: Overrides getTypeLabel() and getDetailsText().
 */
public class LostItem extends ItemReport {

    private static final long serialVersionUID = 1L;

    // Subclass-specific attribute for lost reports
    private String ownerNote;

    /**
     * Default constructor calling parent default constructor.
     */
    public LostItem() {
        super();
        this.ownerNote = "Please contact if found.";
    }

    /**
     * Parameterized constructor for creating a LostItem report with default owner note.
     * Chains to the full constructor using this().
     */
    public LostItem(String reportId, String reporterName, String studentId,
                    String contactInfo, String itemName, String category,
                    String description, String lastSeenLocation, String dateLost) {
        this(reportId, reporterName, studentId, contactInfo, itemName, category,
                description, lastSeenLocation, dateLost, STATUS_ACTIVE,
                "Please contact the owner if found.");
    }

    /**
     * Full parameterized constructor calling the parent constructor with super().
     */
    public LostItem(String reportId, String reporterName, String studentId,
                    String contactInfo, String itemName, String category,
                    String description, String lastSeenLocation, String dateLost,
                    String status, String ownerNote) {
        super(reportId, reporterName, studentId, contactInfo, itemName, category,
                description, lastSeenLocation, dateLost, status);
        this.ownerNote = safeTrim(ownerNote).isEmpty()
                ? "Please contact the owner if found."
                : safeTrim(ownerNote);
    }

    public String getOwnerNote() {
        return ownerNote;
    }

    public void setOwnerNote(String ownerNote) {
        this.ownerNote = safeTrim(ownerNote);
    }

    /**
     * Overrides the abstract method in ItemReport.
     *
     * @return "LOST"
     */
    @Override
    public String getTypeLabel() {
        return "LOST";
    }

    /**
     * Overrides getDetailsText() to present Lost-specific labels.
     *
     * @return Formatted details string for a lost item
     */
    @Override
    public String getDetailsText() {
        String contactDisplay = getContactInfo().isEmpty() ? "Not provided" : getContactInfo();
        return "Report Type        : LOST ITEM\n"
                + "Report ID          : " + getReportId() + "\n"
                + "Status             : " + getStatus() + "\n"
                + "----------------------------------------\n"
                + "Item Name          : " + getItemName() + "\n"
                + "Category           : " + getCategory() + "\n"
                + "Last Seen Location : " + getLocation() + "\n"
                + "Date Lost          : " + getReportDate() + "\n"
                + "Description        : " + getDescription() + "\n"
                + "----------------------------------------\n"
                + "Reported By        : " + getReporterName() + "\n"
                + "Student ID         : " + getStudentId() + "\n"
                + "Owner Contact      : " + contactDisplay + "\n"
                + "Note               : " + ownerNote;
    }
}
