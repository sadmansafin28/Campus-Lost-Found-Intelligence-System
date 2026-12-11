package campuslostfound;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Manages user registration, login authentication, demo account seeding,
 * password changes, and persistence of UserAccount records.
 */
public class AuthManager implements DataRepository {

    public static final String DEFAULT_USERS_FILE = "campus_users.dat";

    private ArrayList<UserAccount> users;
    private String dataFilePath;
    private String lastErrorMessage;

    public AuthManager() {
        this(DEFAULT_USERS_FILE, true);
    }

    public AuthManager(String dataFilePath) {
        this(dataFilePath, true);
    }

    public AuthManager(String dataFilePath, boolean seedDefaults) {
        this.users = new ArrayList<UserAccount>();
        this.dataFilePath = (dataFilePath == null || dataFilePath.trim().isEmpty())
                ? DEFAULT_USERS_FILE
                : dataFilePath.trim();
        this.lastErrorMessage = null;
        boolean loaded = loadUsers();
        if (seedDefaults && loaded && users.isEmpty()) {
            seedDemoAccounts();
        }
    }
    /**
     * Seeds default demo Staff/Admin and Student accounts for instant login and viva demos.
     */
    public void seedDemoAccounts() {
        boolean changed = false;

        if (findUserByUsername("admin") == null) {
            users.add(new StaffUser(
                    "admin",
                    UserAccount.hashPassword("admin123"),
                    "Dr. Mahmud Hasan",
                    "ADMIN-001",
                    "lostfound@university.edu",
                    "Student Affairs",
                    "Lost & Found Coordinator",
                    "Admin Building, Room 104"
            ));
            changed = true;
        }

        if (findUserByUsername("ayesha") == null) {
            users.add(new StudentUser(
                    "ayesha",
                    UserAccount.hashPassword("student123"),
                    "Ayesha Rahman",
                    "STU-2024-014",
                    "ayesha.r@university.edu",
                    "Computer Science & Engineering",
                    "BSc in CSE",
                    "2024"
            ));
            changed = true;
        }

        if (findUserByUsername("rafiq") == null) {
            users.add(new StudentUser(
                    "rafiq",
                    UserAccount.hashPassword("student123"),
                    "Rafiq Hasan",
                    "STU-2023-088",
                    "rafiq.h@university.edu",
                    "Electrical & Electronic Engineering",
                    "BSc in EEE",
                    "2023"
            ));
            changed = true;
        }

        if (changed) {
            saveUsers();
        }
    }

    /**
     * Authenticates a user and throws typed exceptions on invalid input or credentials.
     */
    public UserAccount loginChecked(String username, String rawPassword)
            throws InvalidInputException, AuthenticationException {
        this.lastErrorMessage = null;
        if (isNullOrEmpty(username)) {
            throw new InvalidInputException("Username is required.");
        }
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new InvalidInputException("Password is required.");
        }

        UserAccount user = findUserByUsername(username);
        if (user == null || !user.verifyPassword(rawPassword)) {
            throw new AuthenticationException("Invalid username or password.");
        }
        return user;
    }

    /**
     * Authenticates a user by username and plaintext password.
     *
     * @return Authenticated UserAccount, or null if credentials are invalid
     */
    public UserAccount login(String username, String rawPassword) {
        try {
            return loginChecked(username, rawPassword);
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return null;
        }
    }

    public UserAccount findUserByUsername(String username) {
        if (isNullOrEmpty(username)) {
            return null;
        }
        String target = username.trim();
        for (int i = 0; i < users.size(); i++) {
            UserAccount account = users.get(i);
            if (account.getUsername().equalsIgnoreCase(target)) {
                return account;
            }
        }
        return null;
    }

    public UserAccount findUserByUniversityId(String universityId) {
        if (isNullOrEmpty(universityId)) {
            return null;
        }
        String target = universityId.trim();
        for (int i = 0; i < users.size(); i++) {
            UserAccount account = users.get(i);
            if (account.getUniversityId().equalsIgnoreCase(target)) {
                return account;
            }
        }
        return null;
    }

    public ArrayList<UserAccount> getAllUsers() {
        return new ArrayList<UserAccount>(users);
    }

    public int getUserCount() {
        return users.size();
    }

    public void saveUsersChecked() throws DataStorageException {
        File file = new File(dataFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(users);
        } catch (IOException | SecurityException ex) {
            throw new DataStorageException("Failed to save user accounts: " + ex.getMessage(), ex);
        }
    }

    public boolean saveUsers() {
        try {
            saveUsersChecked();
            return true;
        } catch (DataStorageException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public boolean loadUsers() {
        this.lastErrorMessage = null;
        File file = new File(dataFilePath);
        if (!file.exists()) {
            this.users = new ArrayList<UserAccount>();
            return true;
        }
        if (file.length() == 0) {
            this.users = new ArrayList<UserAccount>();
            this.lastErrorMessage = "User data file '" + dataFilePath + "' is empty or corrupted.";
            return false;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (!(obj instanceof ArrayList<?>)) {
                this.users = new ArrayList<UserAccount>();
                this.lastErrorMessage = "Invalid user data format in '" + dataFilePath + "'.";
                return false;
            }

            ArrayList<?> raw = (ArrayList<?>) obj;
            ArrayList<UserAccount> loaded = new ArrayList<UserAccount>();
            for (int i = 0; i < raw.size(); i++) {
                Object elem = raw.get(i);
                if (elem instanceof UserAccount) {
                    loaded.add((UserAccount) elem);
                } else {
                    throw new ClassCastException("Invalid object inside user account list.");
                }
            }
            this.users = loaded;
            return true;
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            this.users = new ArrayList<UserAccount>();
            this.lastErrorMessage = "Could not load user accounts (file may be corrupted): " + ex.getMessage();
            return false;
        }
    }

    @Override
    public boolean saveData() {
        return saveUsers();
    }

    @Override
    public boolean loadData() {
        return loadUsers();
    }

    @Override
    public String getDataFilePath() {
        return dataFilePath;
    }

    @Override
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    private static boolean isNullOrEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }
}