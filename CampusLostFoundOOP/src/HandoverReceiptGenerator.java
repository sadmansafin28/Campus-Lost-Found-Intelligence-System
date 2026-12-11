package campuslostfound;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
* Generates official Campus Lost & Found Handover Receipts for approved claims
  * and resolved item reports, supporting clipboard copy and UTF-8 .txt export.
  */
public final class HandoverReceiptGenerator {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static String lastErrorMessage = null;

    private HandoverReceiptGenerator() {
    }


    /**
     * Builds a formatted handover reciept for an approved ClamRequest.
     */
    public static String buildClaimHandoverReceipt(ClaimRequest claim, ItemReport report) {
        if (claim == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("         CAMPUS LOST & FOUND OFFICIAL HANDOVER RECEIPT      \n");
        sb.append("============================================================\n");
        sb.append("Generated At      : ").append(LocalDateTime.now().format(TS_FORMAT)).append("\n");
        sb.append("Claim Reference   : ").append(claim.getClaimId()).append("\n");
        sb.append("Claim Status      : ").append(claim.getStatus()).append("\n");
        sb.append("Report Reference  : ").append(claim.getReportId())
                .append(" (").append(claim.getReportType()).append(")\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Item Name         : ").append(claim.getItemName()).append("\n");
        if (report != null) {
            sb.append("Category          : ").append(report.getCategory()).append("\n");
            sb.append("Incident Location : ").append(report.getLocation()).append("\n");
            sb.append("Report Date       : ").append(report.getReportDate()).append("\n");
            sb.append("Description       : ").append(report.getDescription()).append("\n");
            sb.append("Reported By       : ").append(report.getReporterName())
                    .append(" (").append(report.getStudentId()).append(")\n");
        }
        sb.append("------------------------------------------------------------\n");
        sb.append("Claimant Name     : ").append(claim.getClaimantName()).append("\n");
        sb.append("University ID     : ").append(claim.getClaimantStudentId()).append("\n");
        sb.append("Claimant Contact  : ")
                .append(claim.getClaimantContact().isEmpty() ? "Not provided" : claim.getClaimantContact()).append("\n");
        sb.append("Verified Proof    : ").append(claim.getProofDetails()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Approved By       : ")
                .append(claim.getReviewedBy().isEmpty() ? "Campus Desk Coordinator" : claim.getReviewedBy()).append("\n");
        sb.append("Coordinator Notes : ")
                .append(claim.getReviewNotes().isEmpty() ? "Verified and handed over." : claim.getReviewNotes()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Claimant Signature: ___________________   Date: ____________\n");
        sb.append("Desk Officer Sign :---------------\n");
        sb.append("Desk Officer Sign : ___________________   Date: ____________\n");
        return sb.toString();
    }

    /**
     * Builds a formatted resolution receipt for a Resolved ItemReport.
     */
    public static String buildReportResolutionReceipt(ItemReport report, UserAccount issuedBy) {
        if (report == null) {
            return "";
        }
        String officer = (issuedBy == null)
                ? "Campus Desk Coordinator"
                : issuedBy.getFullName() + " (" + issuedBy.getUniversityId() + ")";

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("          CAMPUS LOST & FOUND RESOLUTION SLIP               \n");
        sb.append("============================================================\n");
        sb.append("Generated At      : ").append(LocalDateTime.now().format(TS_FORMAT)).append("\n");
        sb.append("Report ID         : ").append(report.getReportId())
                .append(" (").append(report.getTypeLabel()).append(")\n");
        sb.append("Status            : ").append(report.getStatus()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Item Name         : ").append(report.getItemName()).append("\n");
        sb.append("Category          : ").append(report.getCategory()).append("\n");
        sb.append("Location          : ").append(report.getLocation()).append("\n");
        sb.append("Incident Date     : ").append(report.getReportDate()).append("\n");
        sb.append("Description       : ").append(report.getDescription()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Reporter Name     : ").append(report.getReporterName()).append("\n");
        sb.append("Student ID        : ").append(report.getStudentId()).append("\n");
        sb.append("Issued By         : ").append(officer).append("\n");
        sb.append("============================================================\n");
        return sb.toString();
    }

    /**
     * Saves receipt text to a UTF-8 .txt file and throws checked exceptions on failure.
     */
    public static void saveReceiptToFileChecked(String receiptText, File targetFile)
            throws InvalidInputException, DataStorageException {
        lastErrorMessage = null;
        if (targetFile == null) {
            throw new InvalidInputException("No target file specified.");
        }
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (PrintWriter out = new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8)))) {
            out.print(receiptText == null ? "" : receiptText);
        } catch (IOException | SecurityException ex) {
            throw new DataStorageException("Failed to save receipt: " + ex.getMessage(), ex);
        }
    }

    /**
     * Saves receipt text to a UTF-8 .txt file.
     */
    public static boolean saveReceiptToFile(String receiptText, File targetFile) {
        try {
            saveReceiptToFileChecked(receiptText, targetFile);
            return true;
        } catch (CampusSystemException ex) {
            lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    public static String getLastErrorMessage() {
        return lastErrorMessage;
    }
}

