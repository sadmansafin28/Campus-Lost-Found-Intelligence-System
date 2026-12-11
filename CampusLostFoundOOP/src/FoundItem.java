package campuslostfound;

/**
 * Represents a Found Item report submitted by a student.
 *
 * Demonstrates:
 * - Inheritance: Extends the abstract ItemReport class.
 * - Constructors: Uses super() to call parent constructors and this() for chaining.
 * - Method Overriding: Overrides getTypeLabel() and getDetailsText().
 */
public class FoundItem extends ItemReport {

    private static final long serialVersionUID = 1L;

    // Subclass-specific attribute indicating where the found item is currently kept
    private String custodyLocation;

    /**
     * Default constructor calling parent default constructor.
     */
    public FoundItem() {
        super();
        this.custodyLocation = "Held by finder / Campus Lost & Found Desk";
    }

    /**
     * Parameterized constructor for creating a FoundItem report with default custody info.
     * Chains to the full constructor using this().
     */
    public FoundItem(String reportId, String reporterName, String studentId,
                     String contactInfo, String itemName, String category,
                     String description, String foundLocation, String dateFound) {
        this(reportId, reporterName, studentId, contactInfo, itemName, category,
                description, foundLocation, dateFound, STATUS_ACTIVE,
                "Held by finder / Campus Lost & Found Desk");
    }

    /**
     * Full parameterized constructor calling the parent constructor with super().
     */
    public FoundItem(String reportId, String reporterName, String studentId,
                     String contactInfo, String itemName, String category,
                     String description, String foundLocation, String dateFound,
                     String status, String custodyLocation) {
        super(reportId, reporterName, studentId, contactInfo, itemName, category,
                description, foundLocation, dateFound, status);
        this.custodyLocation = safeTrim(custodyLocation).isEmpty()
                ? "Held by finder / Campus Lost & Found Desk"
                : safeTrim(custodyLocation);
    }

    public String getCustodyLocation() {
        return custodyLocation;
    }

    public void setCustodyLocation(String custodyLocation) {
        this.custodyLocation = safeTrim(custodyLocation);
    }

    /**
     * Overrides the abstract method in ItemReport.
     *
     * @return "FOUND"
     */
    @Override
    public String getTypeLabel() {
        return "FOUND";
    }

    /**
     * Overrides getDetailsText() to present Found-specific labels.
     *
     * @return Formatted details string for a found item
     */
    @Override
    public String getDetailsText() {
        String contactDisplay = getContactInfo().isEmpty() ? "Not provided" : getContactInfo();
        return "Report Type        : FOUND ITEM\n"
                + "Report ID          : " + getReportId() + "\n"
                + "Status             : " + getStatus() + "\n"
                + "----------------------------------------\n"
                + "Item Name          : " + getItemName() + "\n"
                + "Category           : " + getCategory() + "\n"
                + "Found Location     : " + getLocation() + "\n"
                + "Date Found         : " + getReportDate() + "\n"
                + "Description        : " + getDescription() + "\n"
                + "----------------------------------------\n"
                + "Found By           : " + getReporterName() + "\n"
                + "Student ID         : " + getStudentId() + "\n"
                + "Finder Contact     : " + contactDisplay + "\n"
                + "Current Custody    : " + custodyLocation;
    }
}
