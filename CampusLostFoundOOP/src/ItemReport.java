package campuslostfound;

import java.io.Serializable;

/**
 * Abstract base class representing a lost or found item report.
 *
 * Demonstrates:
 * - Abstraction: Abstract class with abstract method getTypeLabel() and getDetailsText().
 * - Encapsulation: All fields are private and accessed via public getters/setters.
 * - Serialization: Implements Serializable for local file persistence.
 */
public abstract class ItemReport implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_RESOLVED = "Resolved";

    private String reportId;
    private String reporterName;
    private String studentId;
    private String contactInfo;
    private String itemName;
    private String category;
    private String description;
    private String location;
    private String reportDate;
    private String status;
    private String imagePath;

    /**
     * Default constructor initializing safe default values.
     */
    public ItemReport() {
        this.reportId = "";
        this.reporterName = "";
        this.studentId = "";
        this.contactInfo = "";
        this.itemName = "";
        this.category = "Other";
        this.description = "";
        this.location = "";
        this.reportDate = "";
        this.status = STATUS_ACTIVE;
        this.imagePath = "";
    }

    /**
     * Parameterized constructor initializing all common report properties.
     *
     * @param reportId     Unique report identifier (e.g., LOST-1001)
     * @param reporterName Full name of the student submitting the report
     * @param studentId    University student ID
     * @param contactInfo  Optional contact information (email or phone)
     * @param itemName     Name/title of the item
     * @param category     Item category
     * @param description  Detailed description of the item
     * @param location     Location where the item was lost or found
     * @param reportDate   Date of incident in YYYY-MM-DD format
     * @param status       Report status ("Active" or "Resolved")
     */
    public ItemReport(String reportId, String reporterName, String studentId,
                      String contactInfo, String itemName, String category,
                      String description, String location, String reportDate,
                      String status) {
        this.reportId = safeTrim(reportId);
        this.reporterName = safeTrim(reporterName);
        this.studentId = safeTrim(studentId);
        this.contactInfo = safeTrim(contactInfo);
        this.itemName = safeTrim(itemName);
        this.category = safeTrim(category);
        this.description = safeTrim(description);
        this.location = safeTrim(location);
        this.reportDate = safeTrim(reportDate);
        setStatus(status);
        this.imagePath = "";
    }

    /**
     * Constructor chaining convenience constructor that defaults status to Active.
     */
    public ItemReport(String reportId, String reporterName, String studentId,
                      String contactInfo, String itemName, String category,
                      String description, String location, String reportDate) {
        this(reportId, reporterName, studentId, contactInfo, itemName,
                category, description, location, reportDate, STATUS_ACTIVE);
    }

    /**
     * Abstract method implemented by subclasses to return "LOST" or "FOUND".
     * Demonstrates Abstraction and Method Overriding / Runtime Polymorphism.
     *
     * @return Type label of this report
     */
    public abstract String getTypeLabel();

    /**
     * Abstract method returning a formatted multi-line summary of the report
     * tailored to Lost or Found reports.
     *
     * @return Formatted detail string for display
     */
    public abstract String getDetailsText();

    // Helper method to prevent null pointer issues on string inputs
    protected String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    // --- Public Getters and Setters (Encapsulation) ---

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = safeTrim(reportId);
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = safeTrim(reporterName);
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = safeTrim(studentId);
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = safeTrim(contactInfo);
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = safeTrim(itemName);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = safeTrim(category);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = safeTrim(description);
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = safeTrim(location);
    }

    public String getReportDate() {
        return reportDate;
    }

    public void setReportDate(String reportDate) {
        this.reportDate = safeTrim(reportDate);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        String cleaned = safeTrim(status);
        if (STATUS_RESOLVED.equalsIgnoreCase(cleaned)) {
            this.status = STATUS_RESOLVED;
        } else {
            this.status = STATUS_ACTIVE;
        }
    }

    /**
     * Checks whether this report has already been resolved.
     *
     * @return true if status is Resolved
     */
    public boolean isResolved() {
        return STATUS_RESOLVED.equalsIgnoreCase(this.status);
    }

    public String getImagePath() {
        return safeTrim(imagePath);
    }

    public void setImagePath(String imagePath) {
        this.imagePath = safeTrim(imagePath);
    }

    public boolean hasPhoto() {
        return !getImagePath().isEmpty();
    }

    @Override
    public String toString() {
        return "[" + getTypeLabel() + "] " + reportId + " - " + itemName + " (" + status + ")";
    }
}
