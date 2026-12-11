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
 /**
     * Submits a new ownership claim request and throws typed exceptions on invalid input or duplicate claims.
     */
    public ClaimRequest submitClaimChecked(ItemReport report, UserAccount claimant,
                                           String contactInfo, String proofDetails)
            throws AuthenticationException, InvalidInputException, DuplicateRecordException, DataStorageException {
        this.lastErrorMessage = null;
        if (report == null) {
            throw new InvalidInputException("Target report cannot be null.");
        }
        if (claimant == null) {
            throw new AuthenticationException("You must be logged in to submit a claim.");
        }
        if (report.isResolved()) {
            throw new InvalidInputException("Report " + report.getReportId()
                    + " is already Resolved and cannot receive claims.");
        }
        if (!claimant.getUniversityId().isEmpty()
                && claimant.getUniversityId().equalsIgnoreCase(report.getStudentId())) {
            throw new InvalidInputException("You cannot submit a claim for your own submitted report.");
        }

        String cleanedProof = proofDetails == null ? "" : proofDetails.trim();
        if (cleanedProof.length() < 8) {
            throw new InvalidInputException("Please enter at least 8 characters describing proof of ownership.");
        }

        for (int i = 0; i < claims.size(); i++) {
            ClaimRequest existing = claims.get(i);
            if (existing.getReportId().equalsIgnoreCase(report.getReportId())
                    && existing.getClaimantUsername().equalsIgnoreCase(claimant.getUsername())
                    && existing.isPending()) {
                throw new DuplicateRecordException("You already have a Pending claim (" + existing.getClaimId()
                        + ") for " + report.getReportId() + ".");
            }
        }

        String contact = (contactInfo == null || contactInfo.trim().isEmpty())
                ? claimant.getEmail()
                : contactInfo.trim();

        ClaimRequest claim = new ClaimRequest(
                generateUniqueClaimId(),
                report.getReportId(),
                report.getItemName(),
                report.getTypeLabel(),
                claimant.getUsername(),
                claimant.getFullName(),
                claimant.getUniversityId(),
                contact,
                cleanedProof
        );

        claims.add(claim);
        try {
            saveClaimsChecked();
            return claim;
        } catch (DataStorageException ex) {
            claims.remove(claims.size() - 1);
            throw ex;
        }
    }
