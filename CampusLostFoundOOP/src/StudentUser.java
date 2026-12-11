package campuslostfound;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Manages lost and found item reports, searching, status updates,
 * dashboard statistics, and local file persistence using Java Serialization.
 *
 * Demonstrates:
 * - Polymorphism: Stores LostItem and FoundItem objects in ArrayList<ItemReport>.
 * - Method Overloading: Provides multiple searchReports() methods.
 * - Parameterized Methods: addReport(), updateStatus(), searchReports(), etc.
 * - Encapsulation: Keeps the report list and file information private.
 *
 * Note: ItemReport must implement Serializable. LostItem and FoundItem
 * inherit serializability if they extend ItemReport.
 */
public class ReportManager {

    // Default storage file.
    public static final String DEFAULT_DATA_FILE = "campus_lost_found.dat";

    // Available item categories.
    public static final String[] ITEM_CATEGORIES = {
        "Electronics",
        "Mobile Phones",
        "Wallets",
        "Bags",
        "Books",
        "Documents",
        "Keys",
        "Accessories",
        "Other"
    };

    private ArrayList<ItemReport> reports;
    private String dataFilePath;
    private String lastErrorMessage;

    /** Default constructor. Uses the default data file. */
    public ReportManager() {
        this(DEFAULT_DATA_FILE);
    }

    /**
     * Parameterized constructor. Loads saved reports from the specified file.
     *
     * @param dataFilePath path of the serialization file
     */
    public ReportManager(String dataFilePath) {
        this.reports = new ArrayList<ItemReport>();
        this.dataFilePath = (dataFilePath == null || dataFilePath.trim().isEmpty())
                ? DEFAULT_DATA_FILE
                : dataFilePath.trim();
        this.lastErrorMessage = null;

        loadReports();
    }

    /**
     * Convenience constructor chaining to full constructor with default batch year.
     */
    public static String validateReportFields(
            String studentName,
            String studentId,
            String itemName,
            String category,
            String description,
            String location,
            String dateText) {

        if (isNullOrEmpty(studentName)) {
            return "Student Name is required.";
        }
        if (isNullOrEmpty(studentId)) {
            return "Student ID is required.";
        }
        if (isNullOrEmpty(itemName)) {
            return "Item Name is required.";
        }
        if (isNullOrEmpty(category)) {
            return "Category is required.";
        }
        if (isNullOrEmpty(description)) {
            return "Description is required.";
        }
        if (isNullOrEmpty(location)) {
            return "Location is required.";
        }
        if (isNullOrEmpty(dateText)) {
            return "Date is required (use YYYY-MM-DD format).";
        }
        if (!isValidDate(dateText)) {
            return "Invalid date format. Please enter a valid calendar date in "
                    + "YYYY-MM-DD format (e.g., 2026-12-04).";
        }

        return null;
    }

    /**
     * Full constructor initializing student-specific details.
     */
    public static boolean isValidDate(String dateText) {
        if (isNullOrEmpty(dateText)) {
            return false;
        }

        String trimmed = dateText.trim();
        if (!trimmed.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }

        try {
            LocalDate.parse(trimmed);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    /** Checks whether a string is null, empty, or contains only spaces. */
    private static boolean isNullOrEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = safeTrim(program);
    }

    public String getBatchYear() {
        return batchYear;
    }

    /** Checks whether the supplied report ID is already in use. */
    public boolean reportIdExists(String reportId) {
        return findReportById(reportId) != null;
    }

    /**
     * Adds a report and saves the updated list automatically.
     * If saving fails, the in-memory addition is rolled back.
     *
     * @param report report to add
     * @return true if the report was added and saved successfully
     */
    public boolean addReport(ItemReport report) {
        lastErrorMessage = null;

        if (report == null) {
            lastErrorMessage = "Cannot add a null report.";
            return false;
        }

        if (isNullOrEmpty(report.getReportId())) {
            lastErrorMessage = "Report ID cannot be empty.";
            return false;
        }

        if (reportIdExists(report.getReportId())) {
            lastErrorMessage = "Duplicate Report ID: " + report.getReportId();
            return false;
        }

        String validationError = validateReportFields(
                report.getReporterName(),
                report.getStudentId(),
                report.getItemName(),
                report.getCategory(),
                report.getDescription(),
                report.getLocation(),
                report.getReportDate());

        if (validationError != null) {
            lastErrorMessage = validationError;
            return false;
        }

        reports.add(report);

        if (!saveReports()) {
            reports.remove(report);
            return false;
        }

        return true;
    }

    /**
     * Finds a report by ID without case sensitivity.
     *
     * @param reportId ID to search for
     * @return matching report, or null when no match exists
     */
    public ItemReport findReportById(String reportId) {
        if (isNullOrEmpty(reportId)) {
            return null;
        }

        String target = reportId.trim();

        for (int i = 0; i < reports.size(); i++) {
            ItemReport current = reports.get(i);
            if (current != null && current.getReportId() != null
                    && current.getReportId().equalsIgnoreCase(target)) {
                return current;
            }
        }

        return null;
    }

    /**
     * Updates a report's status and saves the change automatically.
     * Only Active and Resolved are accepted.
     *
     * @param reportId ID of the report
     * @param newStatus new status
     * @return true when the update is saved successfully
     */
    public boolean updateStatus(String reportId, String newStatus) {
        lastErrorMessage = null;

        if (isNullOrEmpty(reportId)) {
            lastErrorMessage = "Please select a valid report ID.";
            return false;
        }

        if (isNullOrEmpty(newStatus)) {
            lastErrorMessage = "Invalid status. Status must be Active or Resolved.";
            return false;
        }

        String trimmedStatus = newStatus.trim();
        final String normalizedStatus;

        if (ItemReport.STATUS_ACTIVE.equalsIgnoreCase(trimmedStatus)) {
            normalizedStatus = ItemReport.STATUS_ACTIVE;
        } else if (ItemReport.STATUS_RESOLVED.equalsIgnoreCase(trimmedStatus)) {
            normalizedStatus = ItemReport.STATUS_RESOLVED;
        } else {
            lastErrorMessage = "Invalid status. Status must be Active or Resolved.";
            return false;
        }

        ItemReport target = findReportById(reportId);
        if (target == null) {
            lastErrorMessage = "Report not found: " + reportId;
            return false;
        }

        String previousStatus = target.getStatus();
        target.setStatus(normalizedStatus);

        if (!saveReports()) {
            target.setStatus(previousStatus);
            return false;
        }

        return true;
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
