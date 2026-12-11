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

    /**
     * Default constructor using "campus_users.dat" and seeding built-in demo accounts.
     */
    public AuthManager() {
        this(DEFAULT_USERS_FILE, true);
    }

    /**
     * Parameterized constructor using a custom file path and seeding demo accounts.
     */
    public AuthManager(String dataFilePath) {
        this(dataFilePath, true);
    }

    /**
     * Full constructor allowing tests to control whether demo accounts are seeded.
     *
     * @param dataFilePath Path to serialized user accounts file
     * @param seedDefaults Whether to seed default student & admin accounts if empty
     */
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
     * @param username    Entered username
     * @param rawPassword Entered password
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

    /**
     * Registers and saves a new StudentUser account, throwing typed exceptions on error.
     */
    public StudentUser registerStudentChecked(String fullName, String studentId, String department,
                                              String program, String email, String username,
                                              String password, String confirmPassword)
            throws InvalidInputException, DuplicateRecordException, DataStorageException {
        this.lastErrorMessage = null;

        if (isNullOrEmpty(fullName)) {
            throw new InvalidInputException("Full Name is required.");
        }
        if (isNullOrEmpty(studentId)) {
            throw new InvalidInputException("Student ID is required.");
        }
        if (isNullOrEmpty(department)) {
            throw new InvalidInputException("Department is required.");
        }
        if (isNullOrEmpty(username)) {
            throw new InvalidInputException("Username is required.");
        }

        String cleanUsername = username.trim();
        if (cleanUsername.length() < 3 || cleanUsername.contains(" ")) {
            throw new InvalidInputException("Username must be at least 3 characters with no spaces.");
        }
        if (password == null || password.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new InvalidInputException("Password and Confirm Password do not match.");
        }
        if (findUserByUsername(cleanUsername) != null) {
            throw new DuplicateRecordException("Username '" + cleanUsername + "' is already taken.");
        }
        if (findUserByUniversityId(studentId) != null) {
            throw new DuplicateRecordException("An account is already registered for ID: " + studentId.trim());
        }

        StudentUser created = new StudentUser(
                cleanUsername,
                UserAccount.hashPassword(password),
                fullName,
                studentId,
                email,
                department,
                program
        );

        users.add(created);
        try {
            saveUsersChecked();
            return created;
        } catch (DataStorageException ex) {
            users.remove(users.size() - 1);
            throw ex;
        }
    }

    /**
     * Registers and saves a new StudentUser account after strict field validation.
     *
     * @return Newly created StudentUser, or null if validation or persistence failed
     */
    public StudentUser registerStudent(String fullName, String studentId, String department,
                                       String program, String email, String username,
                                       String password, String confirmPassword) {
        try {
            return registerStudentChecked(fullName, studentId, department, program,
                    email, username, password, confirmPassword);
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return null;
        }
    }

    /**
     * Updates an existing user's password with checked exception propagation.
     */
    public void changePasswordChecked(UserAccount user, String currentPassword,
                                      String newPassword, String confirmPassword)
            throws AuthenticationException, InvalidInputException, DataStorageException {
        this.lastErrorMessage = null;
        if (user == null) {
            throw new AuthenticationException("No active user session.");
        }
        if (currentPassword == null || !user.verifyPassword(currentPassword)) {
            throw new AuthenticationException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new InvalidInputException("New password must be at least 6 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new InvalidInputException("New password and confirmation do not match.");
        }

        String oldHash = user.getPasswordHash();
        user.updatePasswordFromPlaintext(newPassword);
        try {
            saveUsersChecked();
        } catch (DataStorageException ex) {
            user.setPasswordHash(oldHash);
            throw ex;
        }
    }

    /**
     * Updates an existing user's password after verifying their current password.
     */
    public boolean changePassword(UserAccount user, String currentPassword,
                                  String newPassword, String confirmPassword) {
        try {
            changePasswordChecked(user, currentPassword, newPassword, confirmPassword);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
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
