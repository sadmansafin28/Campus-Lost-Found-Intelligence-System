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

    /**
     * Submits a new ownership claim request for an active report.
     */
    public ClaimRequest submitClaim(ItemReport report, UserAccount claimant,
                                    String contactInfo, String proofDetails) {
        try {
            return submitClaimChecked(report, claimant, contactInfo, proofDetails);
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return null;
        }
    }

    /**
     * Approves a pending claim (Admin/Staff only) with checked exception propagation.
     */
    public void approveClaimChecked(String claimId, UserAccount reviewer,
                                    String reviewNotes, ReportManager reportManager)
            throws AuthenticationException, InvalidInputException, DataStorageException {
        this.lastErrorMessage = null;
        if (reviewer == null || !reviewer.hasAdminPrivileges()) {
            throw new AuthenticationException("Only Admin accounts can approve ownership claims.");
        }
        ClaimRequest target = findClaimById(claimId);
        if (target == null) {
            throw new InvalidInputException("Claim not found: " + claimId);
        }
        if (!target.isPending()) {
            throw new InvalidInputException("Only Pending claims can be approved.");
        }

        String notes = (reviewNotes == null || reviewNotes.trim().isEmpty())
                ? "Ownership verified and approved for handover."
                : reviewNotes.trim();

        target.setStatus(ClaimRequest.STATUS_APPROVED);
        target.setReviewedBy(reviewer.getFullName() + " (" + reviewer.getUsername() + ")");
        target.setReviewNotes(notes);

        // Reject other pending claims for the same report
        for (int i = 0; i < claims.size(); i++) {
            ClaimRequest other = claims.get(i);
            if (!other.getClaimId().equalsIgnoreCase(target.getClaimId())
                    && other.getReportId().equalsIgnoreCase(target.getReportId())
                    && other.isPending()) {
                other.setStatus(ClaimRequest.STATUS_REJECTED);
                other.setReviewedBy(reviewer.getFullName() + " (" + reviewer.getUsername() + ")");
                other.setReviewNotes("Closed automatically because claim " + target.getClaimId() + " was approved.");
            }
        }

        try {
            saveClaimsChecked();
        } catch (DataStorageException ex) {
            loadClaims();
            throw ex;
        }

        if (reportManager != null) {
            ItemReport linkedReport = reportManager.findReportById(target.getReportId());
            if (linkedReport != null && !linkedReport.isResolved()) {
                reportManager.updateStatusChecked(linkedReport.getReportId(), ItemReport.STATUS_RESOLVED);
            }
        }
    }

    /**
     * Approves a pending claim (Admin/Staff only), auto-resolves the linked report,
     * and auto-rejects any competing pending claims for the same report.
     */
    public boolean approveClaim(String claimId, UserAccount reviewer,
                                String reviewNotes, ReportManager reportManager) {
        try {
            approveClaimChecked(claimId, reviewer, reviewNotes, reportManager);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Rejects a pending claim (Admin/Staff only) with checked exception propagation.
     */
    public void rejectClaimChecked(String claimId, UserAccount reviewer, String reviewNotes)
            throws AuthenticationException, InvalidInputException, DataStorageException {
        this.lastErrorMessage = null;
        if (reviewer == null || !reviewer.hasAdminPrivileges()) {
            throw new AuthenticationException("Only Admin accounts can reject ownership claims.");
        }
        ClaimRequest target = findClaimById(claimId);
        if (target == null) {
            throw new InvalidInputException("Claim not found: " + claimId);
        }
        if (!target.isPending()) {
            throw new InvalidInputException("Only Pending claims can be rejected.");
        }

        String notes = (reviewNotes == null || reviewNotes.trim().isEmpty())
                ? "Ownership verification details did not match."
                : reviewNotes.trim();

        target.setStatus(ClaimRequest.STATUS_REJECTED);
        target.setReviewedBy(reviewer.getFullName() + " (" + reviewer.getUsername() + ")");
        target.setReviewNotes(notes);

        try {
            saveClaimsChecked();
        } catch (DataStorageException ex) {
            loadClaims();
            throw ex;
        }
    }

    /**
     * Rejects a pending claim (Admin/Staff only) with a review note.
     */
    public boolean rejectClaim(String claimId, UserAccount reviewer, String reviewNotes) {
        try {
            rejectClaimChecked(claimId, reviewer, reviewNotes);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Allows a claimant (or admin) to withdraw a Pending claim with checked exceptions.
     */
    public void withdrawClaimChecked(String claimId, UserAccount actor)
            throws AuthenticationException, InvalidInputException, DataStorageException {
        this.lastErrorMessage = null;
        if (actor == null) {
            throw new AuthenticationException("Authentication required.");
        }
        ClaimRequest target = findClaimById(claimId);
        if (target == null) {
            throw new InvalidInputException("Claim not found: " + claimId);
        }
        if (!target.isPending()) {
            throw new InvalidInputException("Only Pending claims can be withdrawn.");
        }
        if (!actor.hasAdminPrivileges()
                && !target.getClaimantUsername().equalsIgnoreCase(actor.getUsername())) {
            throw new AuthenticationException("You can only withdraw your own Pending claims.");
        }

        claims.remove(target);
        try {
            saveClaimsChecked();
        } catch (DataStorageException ex) {
            loadClaims();
            throw ex;
        }
    }

    /**
     * Allows a claimant (or admin) to withdraw a Pending claim.
     */
    public boolean withdrawClaim(String claimId, UserAccount actor) {
        try {
            withdrawClaimChecked(claimId, actor);
            return true;
        } catch (CampusSystemException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    public ClaimRequest findClaimById(String claimId) {
        if (claimId == null || claimId.trim().isEmpty()) {
            return null;
        }
        String target = claimId.trim();
        for (int i = 0; i < claims.size(); i++) {
            ClaimRequest c = claims.get(i);
            if (c.getClaimId().equalsIgnoreCase(target)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Returns claims visible to the given user (all for Staff/Admin, own claims for Students).
     */
    public ArrayList<ClaimRequest> getClaimsForUser(UserAccount user) {
        ArrayList<ClaimRequest> visible = new ArrayList<ClaimRequest>();
        if (user == null) {
            return visible;
        }
        if (user.hasAdminPrivileges()) {
            visible.addAll(claims);
        } else {
            for (int i = 0; i < claims.size(); i++) {
                ClaimRequest c = claims.get(i);
                if (c.getClaimantUsername().equalsIgnoreCase(user.getUsername())
                        || (!user.getUniversityId().isEmpty()
                        && c.getClaimantStudentId().equalsIgnoreCase(user.getUniversityId()))) {
                    visible.add(c);
                }
            }
        }
        Collections.sort(visible);
        return visible;
    }

    public ArrayList<ClaimRequest> getAllClaims() {
        ArrayList<ClaimRequest> copy = new ArrayList<ClaimRequest>(claims);
        Collections.sort(copy);
        return copy;
    }

    public int getPendingClaimsCount() {
        int count = 0;
        for (int i = 0; i < claims.size(); i++) {
            if (claims.get(i).isPending()) {
                count++;
            }
        }
        return count;
    }

    public int getPendingClaimsCountForUser(UserAccount user) {
        ArrayList<ClaimRequest> visible = getClaimsForUser(user);
        int count = 0;
        for (int i = 0; i < visible.size(); i++) {
            if (visible.get(i).isPending()) {
                count++;
            }
        }
        return count;
    }

    public void saveClaimsChecked() throws DataStorageException {
        File file = new File(dataFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(claims);
        } catch (IOException | SecurityException ex) {
            throw new DataStorageException("Failed to save claims: " + ex.getMessage(), ex);
        }
    }

    public boolean saveClaims() {
        try {
            saveClaimsChecked();
            return true;
        } catch (DataStorageException ex) {
            this.lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public boolean loadClaims() {
        this.lastErrorMessage = null;
        File file = new File(dataFilePath);
        if (!file.exists()) {
            this.claims = new ArrayList<ClaimRequest>();
            return true;
        }
        if (file.length() == 0) {
            this.claims = new ArrayList<ClaimRequest>();
            this.lastErrorMessage = "Claims file '" + dataFilePath + "' is empty or corrupted.";
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (!(obj instanceof ArrayList<?>)) {
                this.claims = new ArrayList<ClaimRequest>();
                this.lastErrorMessage = "Invalid claims data format.";
                return false;
            }
            ArrayList<?> raw = (ArrayList<?>) obj;
            ArrayList<ClaimRequest> loaded = new ArrayList<ClaimRequest>();
            for (int i = 0; i < raw.size(); i++) {
                Object elem = raw.get(i);
                if (elem instanceof ClaimRequest) {
                    loaded.add((ClaimRequest) elem);
                } else {
                    throw new ClassCastException("Invalid object inside claims list.");
                }
            }
            this.claims = loaded;
            return true;
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            this.claims = new ArrayList<ClaimRequest>();
            this.lastErrorMessage = "Could not load claims (file may be corrupted): " + ex.getMessage();
            return false;
        }
    }

    @Override
    public boolean saveData() {
        return saveClaims();
    }

    @Override
    public boolean loadData() {
        return loadClaims();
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
