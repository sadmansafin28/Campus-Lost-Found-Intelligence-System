package campuslostfound;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents an ownership claim request submitted by a campus user for an active report.
 *
 * Demonstrates:
 * - Encapsulation: Private claim attributes and safe state transitions.
 * - Interfaces: Implements Serializable and Comparable<ClaimRequest>.
 */
public class ClaimRequest implements Serializable, Comparable<ClaimRequest> {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_APPROVED = "Approved";
    public static final String STATUS_REJECTED = "Rejected";

    private String claimId;
    private String reportId;
    private String itemName;
    private String reportType;
    private String claimantUsername;
    private String claimantName;
    private String claimantStudentId;
    private String claimantContact;
    private String proofDetails;
    private String submittedDateTime;
    private String status;
    private String reviewedBy;
    private String reviewNotes;

    /**
     * Default constructor.
     */
    public ClaimRequest() {
        this.claimId = "";
        this.reportId = "";
        this.itemName = "";
        this.reportType = "FOUND";
        this.claimantUsername = "";
        this.claimantName = "";
        this.claimantStudentId = "";
        this.claimantContact = "";
        this.proofDetails = "";
        this.submittedDateTime = LocalDateTime.now().format(TS_FORMAT);
        this.status = STATUS_PENDING;
        this.reviewedBy = "";
        this.reviewNotes = "";
    }

    /**
     * Convenience constructor chaining to full constructor for a new pending claim.
     */
    public ClaimRequest(String claimId, String reportId, String itemName, String reportType,
                        String claimantUsername, String claimantName, String claimantStudentId,
                        String claimantContact, String proofDetails) {
        this(claimId, reportId, itemName, reportType, claimantUsername, claimantName,
                claimantStudentId, claimantContact, proofDetails,
                LocalDateTime.now().format(TS_FORMAT), STATUS_PENDING, "", "");
    }

    /**
     * Full parameterized constructor.
     */
    public ClaimRequest(String claimId, String reportId, String itemName, String reportType,
                        String claimantUsername, String claimantName, String claimantStudentId,
                        String claimantContact, String proofDetails, String submittedDateTime,
                        String status, String reviewedBy, String reviewNotes) {
        this.claimId = safeTrim(claimId);
        this.reportId = safeTrim(reportId);
        this.itemName = safeTrim(itemName);
        this.reportType = safeTrim(reportType).isEmpty() ? "FOUND" : safeTrim(reportType).toUpperCase();
        this.claimantUsername = safeTrim(claimantUsername);
        this.claimantName = safeTrim(claimantName);
        this.claimantStudentId = safeTrim(claimantStudentId);
        this.claimantContact = safeTrim(claimantContact);
        this.proofDetails = safeTrim(proofDetails);
        this.submittedDateTime = safeTrim(submittedDateTime).isEmpty()
                ? LocalDateTime.now().format(TS_FORMAT)
                : safeTrim(submittedDateTime);
        setStatus(status);
        this.reviewedBy = safeTrim(reviewedBy);
        this.reviewNotes = safeTrim(reviewNotes);
    }

    public boolean isPending() {
        return STATUS_PENDING.equalsIgnoreCase(status);
    }

    public boolean isApproved() {
        return STATUS_APPROVED.equalsIgnoreCase(status);
    }

    public boolean isRejected() {
        return STATUS_REJECTED.equalsIgnoreCase(status);
    }

    public String getDetailsText() {
        String contactDisplay = claimantContact.isEmpty() ? "Not provided" : claimantContact;
        String reviewerDisplay = reviewedBy.isEmpty() ? "Pending Desk Review" : reviewedBy;
        String notesDisplay = reviewNotes.isEmpty() ? "No review notes yet." : reviewNotes;
        return "Claim ID          : " + claimId + "\n"
                + "Claim Status      : " + status + "\n"
                + "Submitted At      : " + submittedDateTime + "\n"
                + "----------------------------------------\n"
                + "Target Report ID  : " + reportId + " (" + reportType + ")\n"
                + "Item Name         : " + itemName + "\n"
                + "----------------------------------------\n"
                + "Claimant Name     : " + claimantName + "\n"
                + "Claimant Username : " + claimantUsername + "\n"
                + "University ID     : " + claimantStudentId + "\n"
                + "Contact Info      : " + contactDisplay + "\n"
                + "Ownership Proof   : " + proofDetails + "\n"
                + "----------------------------------------\n"
                + "Reviewed By       : " + reviewerDisplay + "\n"
                + "Review Notes      : " + notesDisplay;
    }

    private static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    public String getClaimId() {
        return claimId;
    }

    public String getReportId() {
        return reportId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getReportType() {
        return reportType;
    }

    public String getClaimantUsername() {
        return claimantUsername;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public String getClaimantStudentId() {
        return claimantStudentId;
    }

    public String getClaimantContact() {
        return claimantContact;
    }

    public String getProofDetails() {
        return proofDetails;
    }

    public String getSubmittedDateTime() {
        return submittedDateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        String clean = safeTrim(status);
        if (STATUS_APPROVED.equalsIgnoreCase(clean)) {
            this.status = STATUS_APPROVED;
        } else if (STATUS_REJECTED.equalsIgnoreCase(clean)) {
            this.status = STATUS_REJECTED;
        } else {
            this.status = STATUS_PENDING;
        }
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = safeTrim(reviewedBy);
    }

    public String getReviewNotes() {
        return reviewNotes;
    }

    public void setReviewNotes(String reviewNotes) {
        this.reviewNotes = safeTrim(reviewNotes);
    }

    /**
     * Sorts Pending claims first, then newest claim ID descending.
     */
    @Override
    public int compareTo(ClaimRequest other) {
        if (other == null) {
            return -1;
        }
        if (this.isPending() && !other.isPending()) {
            return -1;
        }
        if (!this.isPending() && other.isPending()) {
            return 1;
        }
        return other.claimId.compareToIgnoreCase(this.claimId);
    }

    @Override
    public String toString() {
        return claimId + " -> " + reportId + " (" + status + ")";
    }
}
