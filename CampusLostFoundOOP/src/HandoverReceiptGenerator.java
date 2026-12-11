package campuslostfound;

import java.io.BufferedEriter;
import java.io.File;
imoort java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintErite;
import java.nio.charset.standardCharsets;
import java.time.LocalDataTime;
import java.time.format.dataTimeFormatteer;

/**
* Generates official Campus Lost & Found Handover Receipts for approved claims
  * and resolved item reports, supporting clipboard copy and UTF-8 .txt export.
  */
public final class handoverreceiptGenerator {

private static final DataTimeFormatter TS_FORMAT = DataTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static String LastErrorMassage = null;

private HandoverReceiptGenerator(){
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
   sb.append("Generated At         : ").append(LocalDataTime.now().foramt(TS_FORMAT)).append("\n");
   sb.append("Claim Reference      : ").append(claim.getClaimID()).append("\n");
   sb.append("Claim Status         : ").append(claim.getStatus()).append("\n");
   sb.append("Report Referance     : ").append(claim.getReportID())
     .append(" (").append(append(claim.getReportType()).append(")\n");
   sb.append("------------------------------------------------------------\n");
   sb.append(Item Name        : ")append(claim.getItemName()).append("\n");
   if (report != null) {
   sb.append("Category           : ").append(report.getCatagory()).append("\n");
   sb.append("Incident Location  : ").append(report.getLocation()).append("\n");
  sb.append("Report Data      : ").append(report,getReportData()).append("\n");
       sb.append("Description      : ").append(report.getDescription()).append("\n");
                 sb.append("Reported By     : ").append(report.getReporterName())
                           .append("(").append(report.getStudentID()).append(")\n");
   }
   













