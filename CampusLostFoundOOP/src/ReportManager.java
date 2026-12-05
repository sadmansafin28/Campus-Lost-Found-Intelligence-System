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
    
  
 

