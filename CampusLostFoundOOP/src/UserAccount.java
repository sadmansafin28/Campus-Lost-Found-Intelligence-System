package campuslostfound;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;

/**
 * Abstract base class representing an authenticated campus portal account.
 *
 * Demonstrates:
 * - Abstraction: Abstract methods getRoleLabel(), getRoleDisplayName(),
 *   hasAdminPrivileges(), and getProfileDetailsText().
 * - Encapsulation: Private credentials and profile fields with validation and
 *   SHA-256 password hashing.
 * - Polymorphism: StudentUser and StaffUser share UserAccount references.
 * - Serialization: Implements Serializable for local persistence.
 */
public abstract class UserAccount implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String HASH_SALT = "CampusLostFound#2026";

    private String username;
    private String passwordHash;
    private String fullName;
    private String universityId;
    private String email;
    private String department;
    private String createdDate;

    /**
     * Default constructor initializing safe defaults.
     */
    public UserAccount() {
        this.username = "";
        this.passwordHash = "";
        this.fullName = "";
        this.universityId = "";
        this.email = "";
        this.department = "General";
        this.createdDate = LocalDate.now().toString();
    }

    /**
     * Parameterized constructor initializing all common user account fields.
     *
     * @param username     Unique login username
     * @param passwordHash Pre-hashed password string
     * @param fullName     Full name of the user
     * @param universityId University student or staff ID
     * @param email        Contact email address
     * @param department   Academic or administrative department
     * @param createdDate  Account creation date (YYYY-MM-DD)
     */
    public UserAccount(String username, String passwordHash, String fullName,
                       String universityId, String email, String department,
                       String createdDate) {
        this.username = safeTrim(username);
        this.passwordHash = safeTrim(passwordHash);
        this.fullName = safeTrim(fullName);
        this.universityId = safeTrim(universityId);
        this.email = safeTrim(email);
        this.department = safeTrim(department).isEmpty() ? "General" : safeTrim(department);
        this.createdDate = safeTrim(createdDate).isEmpty()
                ? LocalDate.now().toString()
                : safeTrim(createdDate);
    }

    /**
     * Convenience constructor chaining to the full constructor with today's date.
     */
    public UserAccount(String username, String passwordHash, String fullName,
                       String universityId, String email, String department) {
        this(username, passwordHash, fullName, universityId, email, department,
                LocalDate.now().toString());
    }

    /**
     * Returns the short uppercase role label ("STUDENT" or "ADMIN").
     */
    public abstract String getRoleLabel();

    /**
     * Returns a human-readable role title for UI badges and dialogs.
     */
    public abstract String getRoleDisplayName();

    /**
     * Indicates whether this account has elevated Campus Desk / Admin privileges.
     */
    public abstract boolean hasAdminPrivileges();

    /**
     * Returns formatted multi-line profile information tailored to the user's role.
     */
    public abstract String getProfileDetailsText();

    /**
     * Checks whether this user is authorized to resolve or manage a given report.
     * Admins can manage any report; students can manage reports matching their ID.
     *
     * @param report Report to check authorization for
     * @return true if the user can manage the report
     */
    public boolean canManageReport(ItemReport report) {
        if (report == null) {
            return false;
        }
        if (hasAdminPrivileges()) {
            return true;
        }
        return !universityId.isEmpty()
                && universityId.equalsIgnoreCase(report.getStudentId());
    }

    /**
     * Hashes a plaintext password using SHA-256 with an application salt.
     *
     * @param rawPassword Plaintext password
     * @return Hex-encoded SHA-256 digest
     */
    public static String hashPassword(String rawPassword) {
        String input = (rawPassword == null ? "" : rawPassword) + HASH_SALT;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (int i = 0; i < encoded.length; i++) {
                String piece = Integer.toHexString(0xff & encoded[i]);
                if (piece.length() == 1) {
                    hex.append('0');
                }
                hex.append(piece);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            return Integer.toHexString(input.hashCode());
        }
    }
/**
 * Verifies a plaintext password against the stored password hash.
 *
 * @param rawPassword Candidate plaintext password
 * @return true if it matches
 */
public boolean verifyPassword(String rawPassword) {
    if (rawPassword == null || passwordHash.isEmpty()) {
        return false;
    }
    return passwordHash.equals(hashPassword(rawPassword));
}

/**
 * Updates the stored password hash from a new plaintext password.
 *
 * @param newRawPassword New plaintext password
 */
public void updatePasswordFromPlaintext(String newRawPassword) {
    this.passwordHash = hashPassword(newRawPassword);
}
protected String safeTrim(String value) {
    return value == null ? "" : value.trim();
}

public String getUsername() {
    return username;
}

public void setUsername(String username) {
    this.username = safeTrim(username);
}

public String getPasswordHash() {
    return passwordHash;
}

public void setPasswordHash(String passwordHash) {
    this.passwordHash = safeTrim(passwordHash);
}

public String getFullName() {
    return fullName;
}

public void setFullName(String fullName) {
    this.fullName = safeTrim(fullName);
}
protected String safeTrim(String value) {
    return value == null ? "" : value.trim();
}

public String getUsername() {
    return username;
}

public void setUsername(String username) {
    this.username = safeTrim(username);
}

public String getPasswordHash() {
    return passwordHash;
}

public void setPasswordHash(String passwordHash) {
    this.passwordHash = safeTrim(passwordHash);
}

public String getFullName() {
    return fullName;
}

public void setFullName(String fullName) {
    this.fullName = safeTrim(fullName);
}
/** ID as shown in the UI; subclasses may restyle it without changing the stored value. */
public String getDisplayId() {
    return getUniversityId();
}

public String getUniversityId() {
    return universityId;
}

public void setUniversityId(String universityId) {
    this.universityId = safeTrim(universityId);
}

public String getEmail() {
    return email;
}

public void setEmail(String email) {
    this.email = safeTrim(email);
}

public String getDepartment() {
    return department;
}

public void setDepartment(String department) {
    this.department = safeTrim(department);
}

public String getCreatedDate() {
    return createdDate;
}

public void setCreatedDate(String createdDate) {
    this.createdDate = safeTrim(createdDate);
}

@Override
public String toString() {
    return fullName + " (" + getRoleLabel() + " - " + universityId + ")";
}

