package campuslostfound;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Manages ownership verification claim requests, approval/rejection workflows,
 * duplicate prevention, and local persistence in "campus_claims.dat".
 */
public class ClaimManager implements DataRepository {

    public static final String DEFAULT_CLAIMS_FILE = "campus_claims.dat";

    private ArrayList<ClaimRequest> claims;
    private String dataFilePath;
    private String lastErrorMessage;

    /**
     * Default constructor using "campus_claims.dat".
     */
    public ClaimManager() {
        this(DEFAULT_CLAIMS_FILE);
    }

    /**
     * Parameterized constructor for custom file paths (e.g., tests).
     */
    public ClaimManager(String dataFilePath) {
        this.claims = new ArrayList<ClaimRequest>();
        this.dataFilePath = (dataFilePath == null || dataFilePath.trim().isEmpty())
                ? DEFAULT_CLAIMS_FILE
                : dataFilePath.trim();
        this.lastErrorMessage = null;
        loadClaims();
    }

    public String generateUniqueClaimId() {
        int maxNumber = 1000;
        for (int i = 0; i < claims.size(); i++) {
            String existingId = claims.get(i).getClaimId();
            if (existingId != null && existingId.toUpperCase().startsWith("CLM-")) {
                try {
                    int parsed = Integer.parseInt(existingId.substring(4));
                    if (parsed > maxNumber) {
                        maxNumber = parsed;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore non-numeric IDs
                }
            }
        }
        int next = maxNumber + 1;
        String candidate = "CLM-" + next;
        while (findClaimById(candidate) != null) {
            next++;
            candidate = "CLM-" + next;
        }
        return candidate;
    }
