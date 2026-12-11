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
import java.util.LinkedHashMap;

/**
 * Manages all lost and found item reports, searching, status updates,
 * editing, statistics, and local file persistence using Java Serialization.
 *
 * Demonstrates:
 * - Interface Polymorphism: Implements DataRepository.
 * - Polymorphism: Stores both LostItem and FoundItem objects in ArrayList<ItemReport>.
 * - Method Overloading: Multiple searchReports(...) methods with different parameters.
 * - Parameterized Methods: addReport, updateReport, updateStatus, searchReports, findReportById.
 * - Encapsulation: Private reports list accessed only through public methods.
 */
public class ReportManager implements DataRepository {

    public static final String DEFAULT_DATA_FILE = "campus_lost_found.dat";

    public static final String[] COMMON_CAMPUS_LOCATIONS = {
            "University Library",
            "Main Cafeteria",
            "Science Building",
            "Engineering Block",
            "Student Center",
            "Sports Complex",
            "Central Auditorium",
            "Admin Building",
            "Hostel / Dormitory",
            "Main Gate"
    };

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
     * Validates required fields and date format and throws InvalidInputException on failure.
     */
    public static void validateReportFieldsChecked(String studentName, String studentId,
                                                   String itemName, String category,
                                                   String description, String location,
                                                   String dateText) throws InvalidInputException {
        if (isNullOrEmpty(studentName)) {
            throw new InvalidInputException("Student Name is required.");
        }
        if (isNullOrEmpty(studentId)) {
            throw new InvalidInputException("Student ID is required.");
        }
        if (isNullOrEmpty(itemName)) {
            throw new InvalidInputException("Item Name is required.");
        }
        if (isNullOrEmpty(category)) {
            throw new InvalidInputException("Category is required.");
        }
        if (isNullOrEmpty(description)) {
            throw new InvalidInputException("Description is required.");
        }
        if (isNullOrEmpty(location)) {
            throw new InvalidInputException("Location is required.");
        }
        if (isNullOrEmpty(dateText)) {
            throw new InvalidInputException("Date is required (use YYYY-MM-DD format).");
        }
        if (!isValidDate(dateText)) {
            throw new InvalidInputException(
                    "Invalid date format. Please enter a valid calendar date in YYYY-MM-DD format (e.g., 2026-12-04).");
        }
    }

    /**
     * Validates required fields and date format before creating a report.
     * Contact Information is optional.
     *
     * @return null if all fields are valid, otherwise a clear error message
     */
    public static String validateReportFields(String studentName, String studentId,
                                              String itemName, String category,
                                              String description, String location,
                                              String dateText) {
        try {
            validateReportFieldsChecked(studentName, studentId, itemName, category,
                    description, location, dateText);
            return null;
        } catch (InvalidInputException ex) {
            return ex.getMessage();
        }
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
     * Adds a new report and throws typed domain/storage exceptions on failure.
     */
    public void addReportChecked(ItemReport report)
            throws InvalidInputException, DuplicateRecordException, DataStorageException {
        this.lastErrorMessage = null;
        if (report == null) {
            throw new InvalidInputException("Cannot add a null report.");
        }
        if (isNullOrEmpty(report.getReportId())) {
            throw new InvalidInputException("Report ID cannot be empty.");
        }
        if (reportIdExists(report.getReportId())) {
            throw new DuplicateRecordException("Duplicate Report ID detected: " + report.getReportId());
        }

        validateReportFieldsChecked(
                report.getReporterName(),
                report.getStudentId(),
                report.getItemName(),
                report.getCategory(),
                report.getDescription(),
                report.getLocation(),
                report.getReportDate()
        );

        reports.add(report);
        try {
            saveReportsChecked();
        } catch (DataStorageException ex) {
            reports.remove(reports.size() - 1);
            throw ex;
        }
    }

    /**
     * Adds a new report (LostItem or FoundItem) to the system and saves automatically.
     *
     * @param report ItemReport object (demonstrates polymorphism)
     * @return true if added and saved successfully, false otherwise
     */
    public boolean addReport(ItemReport report) {
        try {
            addReportChecked(report);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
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
     * Updates report status with checked exception propagation.
     */
    public void updateStatusChecked(String reportId, String newStatus)
            throws InvalidInputException, DataStorageException {
        this.lastErrorMessage = null;
        if (isNullOrEmpty(reportId)) {
            throw new InvalidInputException("Please select a valid report ID.");
        }
        if (isNullOrEmpty(newStatus)
                || (!ItemReport.STATUS_ACTIVE.equalsIgnoreCase(newStatus.trim())
                && !ItemReport.STATUS_RESOLVED.equalsIgnoreCase(newStatus.trim()))) {
            throw new InvalidInputException("Invalid status. Status must be Active or Resolved.");
        }

        ItemReport target = findReportById(reportId);
        if (target == null) {
            throw new InvalidInputException("Report not found: " + reportId);
        }

        String previousStatus = target.getStatus();
        target.setStatus(newStatus);
        try {
            saveReportsChecked();
        } catch (DataStorageException ex) {
            target.setStatus(previousStatus);
            throw ex;
        }
    }

    /**
     * Updates the status of an existing report ("Active" or "Resolved")
     * and saves the change automatically.
     *
     * @param reportId  ID of the report to update
     * @param newStatus New status ("Active" or "Resolved")
     * @return true if found, updated, and saved successfully
     */
    public boolean updateStatus(String reportId, String newStatus) {
        try {
            updateStatusChecked(reportId, newStatus);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Updates editable details of an existing report with checked exception handling.
     */
    public void updateReportChecked(String reportId, String itemName, String category,
                                    String description, String location, String reportDate,
                                    String contactInfo, String extraInfo, String imagePath)
            throws InvalidInputException, DataStorageException {
        this.lastErrorMessage = null;
        ItemReport target = findReportById(reportId);
        if (target == null) {
            throw new InvalidInputException("Report not found: " + reportId);
        }

        validateReportFieldsChecked(
                target.getReporterName(),
                target.getStudentId(),
                itemName,
                category,
                description,
                location,
                reportDate
        );

        String prevItemName = target.getItemName();
        String prevCategory = target.getCategory();
        String prevDesc = target.getDescription();
        String prevLoc = target.getLocation();
        String prevDate = target.getReportDate();
        String prevContact = target.getContactInfo();
        String prevImage = target.getImagePath();
        String prevExtra = (target instanceof LostItem)
                ? ((LostItem) target).getOwnerNote()
                : (target instanceof FoundItem ? ((FoundItem) target).getCustodyLocation() : "");

        target.setItemName(itemName);
        target.setCategory(category);
        target.setDescription(description);
        target.setLocation(location);
        target.setReportDate(reportDate);
        target.setContactInfo(contactInfo);
        target.setImagePath(imagePath);
        if (target instanceof LostItem) {
            ((LostItem) target).setOwnerNote(extraInfo);
        } else if (target instanceof FoundItem) {
            ((FoundItem) target).setCustodyLocation(extraInfo);
        }

        try {
            saveReportsChecked();
        } catch (DataStorageException ex) {
            target.setItemName(prevItemName);
            target.setCategory(prevCategory);
            target.setDescription(prevDesc);
            target.setLocation(prevLoc);
            target.setReportDate(prevDate);
            target.setContactInfo(prevContact);
            target.setImagePath(prevImage);
            if (target instanceof LostItem) {
                ((LostItem) target).setOwnerNote(prevExtra);
            } else if (target instanceof FoundItem) {
                ((FoundItem) target).setCustodyLocation(prevExtra);
            }
            throw ex;
        }
    }

    /**
     * Updates editable details of an existing report and persists changes safely.
     */
    public boolean updateReport(String reportId, String itemName, String category,
                                String description, String location, String reportDate,
                                String contactInfo, String extraInfo, String imagePath) {
        try {
            updateReportChecked(reportId, itemName, category, description, location,
                    reportDate, contactInfo, extraInfo, imagePath);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Deletes an existing report with checked exception propagation.
     */
    public void deleteReportChecked(String reportId)
            throws InvalidInputException, DataStorageException {
        this.lastErrorMessage = null;
        if (isNullOrEmpty(reportId)) {
            throw new InvalidInputException("Please select a valid report ID.");
        }

        int targetIndex = -1;
        String targetClean = reportId.trim();
        for (int i = 0; i < reports.size(); i++) {
            if (reports.get(i).getReportId().equalsIgnoreCase(targetClean)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex < 0) {
            throw new InvalidInputException("Report not found: " + reportId);
        }

        ItemReport removed = reports.remove(targetIndex);
        try {
            saveReportsChecked();
        } catch (DataStorageException ex) {
            reports.add(targetIndex, removed);
            throw ex;
        }
    }

    /**
     * Deletes an existing report by its unique ID and saves the updated list.
     *
     * @param reportId ID of the report to remove
     * @return true if found, deleted, and saved successfully
     */
    public boolean deleteReport(String reportId) {
        try {
            deleteReportChecked(reportId);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Returns a defensive copy of all stored reports.
     *
     * @return ArrayList of all ItemReport objects
     */
    public ArrayList<ItemReport> getAllReports() {
        return new ArrayList<ItemReport>(reports);
    }

    // =========================================================================
    // OVERLOADED SEARCH METHODS (Demonstrates Method Overloading)
    // =========================================================================

    /**
     * Overloaded Search Method 1:
     * Searches reports case-insensitively by keyword across item name,
     * category, description, location, and report ID.
     *
     * @param keyword Text to search for (empty returns all reports)
     * @return Matching reports
     */
    public ArrayList<ItemReport> searchReports(String keyword) {
        return searchReports(keyword, "All", "All");
    }

    /**
     * Overloaded Search Method 2:
     * Searches reports using both a keyword and a specific item category.
     *
     * @param keyword  Text to search for
     * @param category Category filter ("All" or empty matches any category)
     * @return Matching reports
     */
    public ArrayList<ItemReport> searchReports(String keyword, String category) {
        return searchReports(keyword, category, "All");
    }

    /**
     * Overloaded Search Method 3:
     * Searches reports by keyword, category, and status/type filter
     * ("All", "Lost", "Found", "Active", or "Resolved").
     *
     * @param keyword      Text to search for
     * @param category     Category filter
     * @param filterOption Filter option ("All", "Lost", "Found", "Active", "Resolved")
     * @return Matching reports
     */
    public ArrayList<ItemReport> searchReports(String keyword, String category, String filterOption) {
        return searchReports(keyword, category, filterOption, null);
    }

    /**
     * Overloaded Search Method 4:
     * Searches reports by keyword, category, status/type filter
     * ("All", "Lost", "Found", "Active", "Resolved", "My Reports"),
     * and optional student ID when filtering for the current user's reports.
     *
     * @param keyword      Text to search for
     * @param category     Category filter
     * @param filterOption Filter option
     * @param studentId    Optional student ID used when filterOption is "My Reports"
     * @return Matching reports
     */
    public ArrayList<ItemReport> searchReports(String keyword, String category,
                                               String filterOption, String studentId) {
        ArrayList<ItemReport> results = new ArrayList<ItemReport>();
        String cleanKeyword = (keyword == null) ? "" : keyword.trim().toLowerCase();
        String cleanCategory = (category == null) ? "All" : category.trim();
        String cleanFilter = (filterOption == null) ? "All" : filterOption.trim();
        String cleanStudentId = (studentId == null) ? "" : studentId.trim();

        for (int i = 0; i < reports.size(); i++) {
            ItemReport report = reports.get(i);

            if ("My Reports".equalsIgnoreCase(cleanFilter)) {
                if (cleanStudentId.isEmpty()
                        || !cleanStudentId.equalsIgnoreCase(report.getStudentId())) {
                    continue;
                }
            } else if (!matchesFilterOption(report, cleanFilter)) {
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

    private boolean matchesKeyword(ItemReport report, String lowerKeyword) {
        return report.getItemName().toLowerCase().contains(lowerKeyword)
                || report.getCategory().toLowerCase().contains(lowerKeyword)
                || report.getDescription().toLowerCase().contains(lowerKeyword)
                || report.getLocation().toLowerCase().contains(lowerKeyword)
                || report.getReportId().toLowerCase().contains(lowerKeyword);
    }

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

    // =========================================================================
    // DASHBOARD SUMMARY COUNTS
    // =========================================================================

    public int getTotalReportsCount() {
        return reports.size();
    }

    public int getLostReportsCount() {
        int count = 0;
        for (int i = 0; i < reports.size(); i++) {
            // Runtime polymorphism: getTypeLabel() resolves to LostItem or FoundItem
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

    public int getActiveReportsCount() {
        return reports.size() - getResolvedReportsCount();
    }

    /**
     * Computes Lost and Found counts per item category for dashboard analytics.
     * Each map entry contains int[]{lostCount, foundCount}.
     */
    public LinkedHashMap<String, int[]> getCategoryLostFoundCounts() {
        LinkedHashMap<String, int[]> counts = new LinkedHashMap<String, int[]>();
        for (int i = 0; i < ITEM_CATEGORIES.length; i++) {
            counts.put(ITEM_CATEGORIES[i], new int[] {0, 0});
        }

        for (int i = 0; i < reports.size(); i++) {
            ItemReport r = reports.get(i);
            String category = r.getCategory();
            if (category == null || category.trim().isEmpty()) {
                category = "Other";
            }
            int[] pair = counts.get(category);
            if (pair == null) {
                pair = new int[] {0, 0};
                counts.put(category, pair);
            }
            if ("LOST".equalsIgnoreCase(r.getTypeLabel())) {
                pair[0]++;
            } else if ("FOUND".equalsIgnoreCase(r.getTypeLabel())) {
                pair[1]++;
            }
        }
        return counts;
    }

    // =========================================================================
    // LOCAL FILE PERSISTENCE (JAVA SERIALIZATION)
    // =========================================================================

    /**
     * Saves the ArrayList of reports and throws DataStorageException on I/O failure.
     */
    public void saveReportsChecked() throws DataStorageException {
        File file = new File(dataFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(reports);
        } catch (IOException | SecurityException ex) {
            throw new DataStorageException(
                    "Failed to save reports to '" + dataFilePath + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Saves the ArrayList of reports to the local binary data file.
     *
     * @return true if saved successfully
     */
    public boolean saveReports() {
        try {
            saveReportsChecked();
            return true;
        } catch (DataStorageException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Loads reports and throws DataStorageException if the storage file is empty or corrupted.
     */
    @SuppressWarnings("unchecked")
    public void loadReportsChecked() throws DataStorageException {
        this.lastErrorMessage = null;
        File file = new File(dataFilePath);

        if (!file.exists()) {
            this.reports = new ArrayList<ItemReport>();
            return;
        }

        if (file.length() == 0) {
            this.reports = new ArrayList<ItemReport>();
            throw new DataStorageException("The data file '" + dataFilePath
                    + "' is empty or corrupted. Starting with an empty report list.");
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object loadedObj = in.readObject();
            if (!(loadedObj instanceof ArrayList<?>)) {
                this.reports = new ArrayList<ItemReport>();
                throw new DataStorageException("Invalid data format in '" + dataFilePath
                        + "'. Starting with an empty report list.");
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
        } catch (IOException | ClassNotFoundException | ClassCastException | SecurityException ex) {
            this.reports = new ArrayList<ItemReport>();
            throw new DataStorageException("Could not load saved reports from '" + dataFilePath
                    + "' (file may be corrupted): " + ex.getMessage(), ex);
        }
    }

    /**
     * Loads reports from the local binary data file.
     * Handles missing files safely without crashing and reports corrupted files clearly.
     *
     * @return true if loaded cleanly or no file exists yet; false if the file is corrupted/unreadable
     */
    public boolean loadReports() {
        try {
            loadReportsChecked();
            return true;
        } catch (DataStorageException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Adds sample Lost and Found reports for demonstration and viva presentation.
     * Generates unique IDs sequentially and skips samples that are already present.
     *
     * @return Number of sample reports added
     */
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

    @Override
    public boolean saveData() {
        return saveReports();
    }

    @Override
    public boolean loadData() {
        return loadReports();
    }

    @Override
    public String getDataFilePath() {
        return dataFilePath;
    }

    @Override
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }
}

