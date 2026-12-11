package campuslostfound;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
/**
 * Records and persists system audit activity events in "campus_activity.dat".
 */

public class ActivityLogger implements DataRepository {

    public static final String DEFAULT_ACTIVITY_FILE = "campus_activity.dat";
    private static final int MAX_LOG_ENTRIES = 250;

    private ArrayList<ActivityLogEntry> entries;
    private String dataFilePath;
    private String lastErrorMessage;
