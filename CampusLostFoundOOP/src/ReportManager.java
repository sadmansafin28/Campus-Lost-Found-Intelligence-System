package campuslostfound;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Manages all lost and found item reports, searching, status updates,
 * statistics, and local file persistence using Java Serialization.
 *
 * Demonstrates:
 * - Polymorphism: Stores both LostItem and FoundItem objects in ArrayList<ItemReport>.
 * - Method Overloading: Multiple searchReports(...) methods with different parameters.
 * - Parameterized Methods: addReport, updateStatus, searchReports, findReportById.
 * - Encapsulation: Private reports list accessed only through public methods.
 */
public class ReportManager {

    public static final String DEFAULT_DATA_FILE = "campus_lost_found.dat";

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

    /**
     * Default constructor using the default storage file "campus_lost_found.dat".
     * Uses constructor chaining with this(...).
     */
    public ReportManager() {
        this(DEFAULT_DATA_FILE);
    }

    /**
     * Parameterized constructor allowing a custom file path (useful for testing).
     * Automatically loads saved reports when initialized.
     *
     * @param dataFilePath Path to the serialized data file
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
     * Validates required fields and date format before creating a report.
     * Contact Information is optional.
     *
     * @return null if all fields are valid, otherwise a clear error message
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
            return "Invalid date format. Please enter a valid calendar date in YYYY-MM-DD format (e.g., 2026-12-04).";
        }

        return null;
    }

    /**
     * Checks whether a date string strictly matches YYYY-MM-DD and represents a real date.
     *
     * @param dateText Date string to verify
     * @return true if valid YYYY-MM-DD calendar date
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

    private static boolean isNullOrEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    /**
     * Generates a unique report ID (e.g., LOST-1001 or FOUND-1001)
     * that will never collide with existing saved reports.
     *
     * @param typePrefix "LOST" or "FOUND"
     * @return Unique report ID string
     */
    public String generateUniqueReportId(String typePrefix) {
        String prefix = (typePrefix == null || typePrefix.trim().isEmpty())
                ? "REP"
                : typePrefix.trim().toUpperCase();

        int maxNumber = 1000;
        for (int i = 0; i < reports.size(); i++) {
            String existingId = reports.get(i).getReportId();
            if (existingId != null && existingId.toUpperCase().startsWith(prefix + "-")) {
                String numberPart = existingId.substring(prefix.length() + 1);
                try {
                    int parsed = Integer.parseInt(numberPart);
                    if (parsed > maxNumber) {
                        maxNumber = parsed;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore non-numeric custom IDs
                }
            }
        }

        int nextNumber = maxNumber + 1;
        String candidate = prefix + "-" + nextNumber;
        while (reportIdExists(candidate)) {
            nextNumber++;
            candidate = prefix + "-" + nextNumber;
        }
        return candidate;
    }

    /**
     * Checks whether a report ID is already present in the list.
     *
     * @param reportId Report ID to check
     * @return true if duplicate exists
     */
    public boolean reportIdExists(String reportId) {
        return findReportById(reportId) != null;
    }

    /**
     * Adds a new report (LostItem or FoundItem) to the system and saves automatically.
     *
     * @param report ItemReport object (demonstrates polymorphism)
     * @return true if added and saved successfully, false otherwise
     */
    public boolean addReport(ItemReport report) {
        this.lastErrorMessage = null;
        if (report == null) {
            this.lastErrorMessage = "Cannot add a null report.";
            return false;
        }

        if (isNullOrEmpty(report.getReportId())) {
            this.lastErrorMessage = "Report ID cannot be empty.";
            return false;
        }

        if (reportIdExists(report.getReportId())) {
            this.lastErrorMessage = "Duplicate Report ID detected: " + report.getReportId();
            return false;
        }

        String validationError = validateReportFields(
                report.getReportName(),
                report.getStudentId(),
                report.getItemName(),
                report.getCategory(),
                report.getDescription(),
                report.getLocation(),
                report.getReportDate()
        );
        if (validationError != null) {
            this.lastErrorMessage = validationError;
            return false;
        }

        reports.add(report);
        if (!saveReports()) {
            // Roll back in-memory add if persistence fails
            reports.remove(reports.size() - 1);
            return false;
        }
        return true;
    }

    /**
     * Finds a report by its unique ID (case-insensitive).
     *
     * @param reportId Report ID to look up
     * @return Matching ItemReport or null if not found
     */
    public ItemReport findReportById(String reportId) {
        if (isNullOrEmpty(reportId)) {
            return null;
        }
        String target = reportId.trim();
        for (int i = 0; i < reports.size(); i++) {
            ItemReport current = reports.get(i);
            if (current.getReportId().equalsIgnoreCase(target)) {
                return current;
            }
        }
        return null;
    }
    /**
     * Returns a copy of all reports (used by MatchEngine).
     */
    public ArrayList<ItemReport> getAllReports() {
        return new ArrayList<ItemReport>(reports);
    }

    /**
     * Returns the last error message, or null if there was none.
     */
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    /**
     * Loads saved reports from the data file (if it exists).
     */
    @SuppressWarnings("unchecked")
    private void loadReports() {
        File file = new File(dataFilePath);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object data = in.readObject();
            if (data instanceof ArrayList) {
                reports = (ArrayList<ItemReport>) data;
            }
        } catch (IOException | ClassNotFoundException ex) {
            lastErrorMessage = "Could not load saved reports: " + ex.getMessage();
            reports = new ArrayList<ItemReport>();
        }
    }

    /**
     * Saves all reports to the data file.
     *
     * @return true if saved successfully
     */
    private boolean saveReports() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(dataFilePath))) {
            out.writeObject(reports);
            return true;
        } catch (IOException ex) {
            lastErrorMessage = "Could not save reports: " + ex.getMessage();
            return false;
        }
    }
}


    
