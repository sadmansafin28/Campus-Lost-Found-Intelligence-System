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
 * <p>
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
                report.getReporterName(),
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

    // changes a report's status (Active/Resolved) and saves it
    public boolean updateStatus(String reportId, String newStatus) {
        this.lastErrorMessage = null;
        if (isNullOrEmpty(reportId)) {
            this.lastErrorMessage = "Please select a valid report ID.";
            return false;
        }

        if (isNullOrEmpty(newStatus)
                || (!ItemReport.STATUS_ACTIVE.equalsIgnoreCase(newStatus.trim())
                && !ItemReport.STATUS_RESOLVED.equalsIgnoreCase(newStatus.trim()))) {
            this.lastErrorMessage = "Invalid status. Status must be Active or Resolved.";
            return false;
        }

        ItemReport target = findReportById(reportId);
        if (target == null) {
            this.lastErrorMessage = "Report not found: " + reportId;
            return false;
        }

        String previousStatus = target.getStatus();
        target.setStatus(newStatus);
        if (!saveReports()) {
            target.setStatus(previousStatus);
            return false;
        }
        return true;
    }

    // returns a copy of all reports
    public ArrayList<ItemReport> getAllReports() {
        return new ArrayList<ItemReport>(reports);
    }


    // search by keyword only
    public ArrayList<ItemReport> searchReports(String keyword) {
        return searchReports(keyword, "All", "All");
    }

    // search by keyword and category
    public ArrayList<ItemReport> searchReports(String keyword, String category) {
        return searchReports(keyword, category, "All");
    }

    // search by keyword, category and filter ("All", "Lost", "Found", "Active", "Resolved")
    public ArrayList<ItemReport> searchReports(String keyword, String category, String filterOption) {
        ArrayList<ItemReport> results = new ArrayList<ItemReport>();
        String cleanKeyword = (keyword == null) ? "" : keyword.trim().toLowerCase();
        String cleanCategory = (category == null) ? "All" : category.trim();
        String cleanFilter = (filterOption == null) ? "All" : filterOption.trim();

        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);

            if (!matchesFilterOption(report, cleanFilter)) {
                continue;
            }

            if (!cleanCategory.isEmpty()
                    && !"All".equalsIgnoreCase(cleanCategory)
                    && !"All Categories".equalsIgnoreCase(cleanCategory)
                    && !report.getCategory().equalsIgnoreCase(cleanCategory)) {
                continue;
            }

            if (cleanKeyword.isEmpty() || matchesKeyword(report, cleanKeyword)) {
                results.add(report);
            }
        }
        return results;
    }

    // true if keyword is inside name, category, description, location or id
    private boolean matchesKeyword(ItemReport report, String lowerKeyword) {
        return report.getItemName().toLowerCase().contains(lowerKeyword)
                || report.getCategory().toLowerCase().contains(lowerKeyword)
                || report.getDescription().toLowerCase().contains(lowerKeyword)
                || report.getLocation().toLowerCase().contains(lowerKeyword)
                || report.getReportId().toLowerCase().contains(lowerKeyword);
    }

    // checks type (Lost/Found) or status (Active/Resolved) filter
    private boolean matchesFilterOption(ItemReport report, String filterOption) {
        if ("All".equalsIgnoreCase(filterOption) || filterOption.isEmpty()) {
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
        return true;
    }

    // dashboard counts
    public int getTotalReportsCount() {
        return reports.size();
    }

    public int getLostReportsCount() {
        int count = 0;
        for (int i = 0; i < reports.size(); i++) {
            if ("LOST".equalsIgnoreCase(reports.get(i).getTypeLabel())) {
                count++;
            }
        }
        return count;
    }

    public int getFoundReportsCount() {
        int count = 0;
        for (int i = 0; i < reports.size(); i++) {
            if ("FOUND".equalsIgnoreCase(reports.get(i).getTypeLabel())) {
                count++;
            }
        }
        return count;
    }

    public int getResolvedReportsCount() {
        int count = 0;
        for (int i = 0; i < reports.size(); i++) {
            if (reports.get(i).isResolved()) {
                count++;
            }
        }
        return count;
    }

    // saves all reports to the data file
    public boolean saveReports() {
        File file = new File(dataFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(reports);
            return true;
        } catch (IOException ex) {
            this.lastErrorMessage = "Failed to save reports to '" + dataFilePath + "': " + ex.getMessage();
            return false;
        }
    }

    // loads reports from the data file; a missing file is fine, a corrupted file gives an error message
    public boolean loadReports() {
        this.lastErrorMessage = null;
        File file = new File(dataFilePath);

        if (!file.exists()) {
            this.reports = new ArrayList<ItemReport>();
            return true;
        }

        if (file.length() == 0) {
            this.reports = new ArrayList<ItemReport>();
            this.lastErrorMessage = "The data file '" + dataFilePath
                    + "' is empty or corrupted. Starting with an empty report list.";
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object loadedObj = in.readObject();
            if (!(loadedObj instanceof ArrayList<?>)) {
                this.reports = new ArrayList<ItemReport>();
                this.lastErrorMessage = "Invalid data format in '" + dataFilePath
                        + "'. Starting with an empty report list.";
                return false;
            }

            ArrayList<?> rawList = (ArrayList<?>) loadedObj;
            ArrayList<ItemReport> validatedList = new ArrayList<ItemReport>();
            for (int i = 0; i < rawList.size(); i++) {
                Object element = rawList.get(i);
                if (element instanceof ItemReport) {
                    validatedList.add((ItemReport) element);
                } else {
                    throw new ClassCastException("Unexpected object found inside saved report list.");
                }
            }

            this.reports = validatedList;
            return true;
        }
        catch (IOException | ClassNotFoundException | ClassCastException ex) {
            this.reports = new ArrayList<ItemReport>();
            this.lastErrorMessage = "Could not load saved reports from '" + dataFilePath
                    + "' (file may be corrupted): " + ex.getMessage();
            return false;
        }
    }


    // adds sample lost/found reports for demo, skips ones already present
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

    // adds one sample report only if the same one is not already saved
    private boolean addSampleIfNotPresent(String type, String reporterName, String studentId,
                                          String contactInfo, String itemName, String category,
                                          String description, String location, String reportDate) {
        for (int i = 0; i < reports.size(); i++) {
            ItemReport existing = reports.get(i);
            if (existing.getTypeLabel().equalsIgnoreCase(type)
                    && existing.getReporterName().equalsIgnoreCase(reporterName)
                    && existing.getItemName().equalsIgnoreCase(itemName)
                    && existing.getReportDate().equals(reportDate)) {
                return false;
            }
        }

        String id = generateUniqueReportId(type);
        ItemReport sample = "LOST".equalsIgnoreCase(type)
                ? new LostItem(id, reporterName, studentId, contactInfo,
                itemName, category, description, location, reportDate)
                : new FoundItem(id, reporterName, studentId, contactInfo,
                itemName, category, description, location, reportDate);
        return addReport(sample);
    }

    public String getDataFilePath() {
        return dataFilePath;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }
}



    
