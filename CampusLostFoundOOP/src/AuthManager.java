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
        loadUsers();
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