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
     * Validates the required report fields and date format.
     * Contact information is optional and is therefore not validated here.
     *
     * @return null when all required fields are valid; otherwise an error message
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
     * Checks whether a string strictly matches YYYY-MM-DD and is a real date.
     *
     * @param dateText date string to check
     * @return true when the date is valid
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

    /**
     * Generates an unused ID such as LOST-1001 or FOUND-1001.
     *
     * @param typePrefix report type prefix, normally LOST or FOUND
     * @return a unique report ID
     */
    public String generateUniqueReportId(String typePrefix) {
        String prefix = isNullOrEmpty(typePrefix)
                ? "REP"
                : typePrefix.trim().toUpperCase(Locale.ROOT);

        int maxNumber = 1000;

        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);
            if (report == null) {
                continue;
            }

            String existingId = report.getReportId();
            if (existingId != null
                    && existingId.toUpperCase(Locale.ROOT).startsWith(prefix + "-")) {

                String numberPart = existingId.substring(prefix.length() + 1);
                try {
                    int parsed = Integer.parseInt(numberPart);
                    if (parsed > maxNumber) {
                        maxNumber = parsed;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore IDs that do not end with a number.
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

    /**
     * Returns a new list containing the stored report references.
     * The list itself is copied, but the ItemReport objects are not deep-copied.
     */
    public ArrayList<ItemReport> getAllReports() {
        return new ArrayList<ItemReport>(reports);
    }

    // -------------------------------------------------------------------------
    // OVERLOADED SEARCH METHODS
    // -------------------------------------------------------------------------

    /** Searches by keyword only. An empty keyword returns all reports. */
    public ArrayList<ItemReport> searchReports(String keyword) {
        return searchReports(keyword, "All", "All");
    }

    /** Searches by keyword and category. */
    public ArrayList<ItemReport> searchReports(String keyword, String category) {
        return searchReports(keyword, category, "All");
    }

    /**
     * Searches by keyword, category, and type/status filter.
     * Supported filters: All, Lost, Found, Active, and Resolved.
     */
    public ArrayList<ItemReport> searchReports(
            String keyword, String category, String filterOption) {

        ArrayList<ItemReport> results = new ArrayList<ItemReport>();

        String cleanKeyword = (keyword == null)
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);
        String cleanCategory = (category == null) ? "All" : category.trim();
        String cleanFilter = (filterOption == null) ? "All" : filterOption.trim();

        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);
            if (report == null) {
                continue;
            }

            if (!matchesFilterOption(report, cleanFilter)) {
                continue;
            }

            if (!cleanCategory.isEmpty()
                    && !"All".equalsIgnoreCase(cleanCategory)
                    && !"All Categories".equalsIgnoreCase(cleanCategory)
                    && !equalsIgnoreCaseSafe(report.getCategory(), cleanCategory)) {
                continue;
            }

            if (cleanKeyword.isEmpty() || matchesKeyword(report, cleanKeyword)) {
                results.add(report);
            }
        }

        return results;
    }

    /** Checks the keyword against the report's searchable fields safely. */
    private boolean matchesKeyword(ItemReport report, String lowerKeyword) {
        return containsIgnoreCase(report.getItemName(), lowerKeyword)
                || containsIgnoreCase(report.getCategory(), lowerKeyword)
                || containsIgnoreCase(report.getDescription(), lowerKeyword)
                || containsIgnoreCase(report.getLocation(), lowerKeyword)
                || containsIgnoreCase(report.getReportId(), lowerKeyword);
    }

    private boolean containsIgnoreCase(String text, String keyword) {
        return text != null
                && text.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private boolean equalsIgnoreCaseSafe(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }

    /** Checks whether a report matches a Lost/Found/Active/Resolved filter. */
    private boolean matchesFilterOption(ItemReport report, String filterOption) {
        if (filterOption == null || filterOption.isEmpty()
                || "All".equalsIgnoreCase(filterOption)) {
            return true;
        }

        if ("Lost".equalsIgnoreCase(filterOption)) {
            return "LOST".equalsIgnoreCase(report.getTypeLabel());
        }
        if ("Found".equalsIgnoreCase(filterOption)) {
            return "FOUND".equalsIgnoreCase(report.getTypeLabel());
        }
        if ("Active".equalsIgnoreCase(filterOption)) {
            return ItemReport.STATUS_ACTIVE.equalsIgnoreCase(report.getStatus());
        }
        if ("Resolved".equalsIgnoreCase(filterOption)) {
            return ItemReport.STATUS_RESOLVED.equalsIgnoreCase(report.getStatus());
        }

        // Keep the original behavior: an unknown filter does not hide reports.
        return true;
    }

    // -------------------------------------------------------------------------
    // DASHBOARD STATISTICS
    // -------------------------------------------------------------------------

    public int getTotalReportsCount() {
        return reports.size();
    }

    public int getLostReportsCount() {
        int count = 0;
        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);
            if (report != null && "LOST".equalsIgnoreCase(report.getTypeLabel())) {
                count++;
            }
        }
        return count;
    }

    public int getFoundReportsCount() {
        int count = 0;
        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);
            if (report != null && "FOUND".equalsIgnoreCase(report.getTypeLabel())) {
                count++;
            }
        }
        return count;
    }

    public int getResolvedReportsCount() {
        int count = 0;
        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);
            if (report != null && report.isResolved()) {
                count++;
            }
        }
        return count;
    }

    // -------------------------------------------------------------------------
    // LOCAL FILE PERSISTENCE (JAVA SERIALIZATION)
    // -------------------------------------------------------------------------

    /**
     * Saves reports to a temporary file first, then replaces the original file.
     * This helps protect the previous data file if writing is interrupted.
     *
     * @return true if saving succeeds
     */
    public boolean saveReports() {
        File file = new File(dataFilePath);
        Path targetPath = file.toPath();
        Path temporaryPath = targetPath.resolveSibling(file.getName() + ".tmp");

        try {
            Path parent = targetPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(temporaryPath.toFile()))) {
                out.writeObject(reports);
                out.flush();
            }

            try {
                Files.move(temporaryPath, targetPath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                // Some file systems do not support atomic moves.
                Files.move(temporaryPath, targetPath,
                        StandardCopyOption.REPLACE_EXISTING);
            }

            lastErrorMessage = null;
            return true;

        } catch (IOException ex) {
            try {
                Files.deleteIfExists(temporaryPath);
            } catch (IOException ignored) {
                // Keep the original saving error as the useful error message.
            }

            lastErrorMessage = "Failed to save reports to '" + dataFilePath
                    + "': " + ex.getMessage();
            return false;
        }
    }

    /**
     * Loads reports from the serialization file.
     * A missing file is treated as a new, empty data store.
     *
     * @return true if loading succeeds or the file does not exist
     */
    public boolean loadReports() {
        lastErrorMessage = null;
        File file = new File(dataFilePath);

        if (!file.exists()) {
            reports = new ArrayList<ItemReport>();
            return true;
        }

        if (file.length() == 0) {
            reports = new ArrayList<ItemReport>();
            lastErrorMessage = "The data file '" + dataFilePath
                    + "' is empty or corrupted. Starting with an empty report list.";
            return false;
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(file))) {

            Object loadedObject = in.readObject();
            if (!(loadedObject instanceof ArrayList<?>)) {
                throw new IOException("Saved data is not an ArrayList.");
            }

            ArrayList<?> rawList = (ArrayList<?>) loadedObject;
            ArrayList<ItemReport> validatedReports = new ArrayList<ItemReport>();

            for (int i = 0; i < rawList.size(); i++) {
                Object element = rawList.get(i);
                if (!(element instanceof ItemReport)) {
                    throw new IOException(
                            "Unexpected object found inside the saved report list.");
                }
                validatedReports.add((ItemReport) element);
            }

            reports = validatedReports;
            return true;

        } catch (IOException | ClassNotFoundException ex) {
            reports = new ArrayList<ItemReport>();
            lastErrorMessage = "Could not load saved reports from '" + dataFilePath
                    + "' (the file may be corrupted or incompatible): "
                    + ex.getMessage();
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // SAMPLE DEMO DATA
    // -------------------------------------------------------------------------

    /** Adds sample reports for demonstration and returns the number added. */
    public int loadSampleDemoData() {
        int addedCount = 0;

        if (addSampleIfNotPresent("LOST", "Ayesha Rahman", "STU-2024-014",
                "ayesha.r@university.edu | 01711-000111",
                "Samsung Phone", "Electronics",
                "Black Samsung smartphone with a blue cover.",
                "University Library", "2026-12-01")) {
            addedCount++;
        }

        if (addSampleIfNotPresent("FOUND", "Rafiq Hasan", "STU-2023-088",
                "rafiq.h@university.edu | 01812-222333",
                "Samsung Mobile Phone", "Electronics",
                "Black phone with a blue back cover.",
                "University Library", "2026-12-02")) {
            addedCount++;
        }

        if (addSampleIfNotPresent("LOST", "Nadia Karim", "STU-2025-042",
                "nadia.k@university.edu",
                "Black Leather Wallet", "Wallets",
                "Brown and black leather wallet containing student ID card and library card.",
                "Main Cafeteria", "2026-12-02")) {
            addedCount++;
        }

        if (addSampleIfNotPresent("FOUND", "Tariq Ahmed", "STU-2024-119",
                "tariq.a@university.edu",
                "Leather Wallet", "Wallets",
                "Black leather wallet with a student ID card inside.",
                "Cafeteria", "2026-12-03")) {
            addedCount++;
        }

        if (addSampleIfNotPresent("LOST", "Sadia Islam", "STU-2025-105",
                "sadia.i@university.edu",
                "Silver Hostel Keys", "Keys",
                "Bunch of three silver keys with a red plastic keychain.",
                "Science Building Room 302", "2026-12-03")) {
            addedCount++;
        }

        if (addSampleIfNotPresent("FOUND", "Imran Chowdhury", "STU-2022-055",
                "imran.c@university.edu",
                "Blue Sports Water Bottle", "Accessories",
                "Insulated blue stainless steel bottle left near the basketball court.",
                "Sports Complex", "2026-12-03")) {
            addedCount++;
        }

        return addedCount;
    }

    /** Adds one sample only if an equivalent sample is not already saved. */
    private boolean addSampleIfNotPresent(
            String type,
            String reporterName,
            String studentId,
            String contactInfo,
            String itemName,
            String category,
            String description,
            String location,
            String reportDate) {

        boolean isLost = "LOST".equalsIgnoreCase(type);
        boolean isFound = "FOUND".equalsIgnoreCase(type);

        if (!isLost && !isFound) {
            return false;
        }

        for (int i = 0; i < reports.size(); i++) {
            ItemReport existing = reports.get(i);
            if (existing != null
                    && equalsIgnoreCaseSafe(existing.getTypeLabel(), type)
                    && equalsIgnoreCaseSafe(existing.getReporterName(), reporterName)
                    && equalsIgnoreCaseSafe(existing.getItemName(), itemName)
                    && reportDate != null
                    && reportDate.equals(existing.getReportDate())) {
                return false;
            }
        }

        String id = generateUniqueReportId(type);
        ItemReport sample;

        if (isLost) {
            sample = new LostItem(id, reporterName, studentId, contactInfo,
                    itemName, category, description, location, reportDate);
        } else {
            sample = new FoundItem(id, reporterName, studentId, contactInfo,
                    itemName, category, description, location, reportDate);
        }

        return addReport(sample);
    }

    public String getDataFilePath() {
        return dataFilePath;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }
}
