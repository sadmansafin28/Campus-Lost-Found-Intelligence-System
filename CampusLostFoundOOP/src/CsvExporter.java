package campuslostfound;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Utility class exporting Lost & Found reports and claim records to UTF-8 CSV files
 * compatible with Microsoft Excel and Google Sheets.
 */

public final class CsvExporter {

    private static String lastErrorMessage = null;

    private CsvExporter() {
    }
    /**
     * Exports a list of ItemReport objects and throws checked exceptions on failure.
     */
    public static void exportReportsToCsvChecked(List<ItemReport> reports, File targetFile)
            throws InvalidInputException, DataStorageException {
        lastErrorMessage = null;
        if (targetFile == null) {
            throw new InvalidInputException("No target file specified.");
        }
        if (reports == null) {
            throw new InvalidInputException("Report list cannot be null.");
        }

        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8)))) {
            writer.println("Report ID,Type,Item Name,Category,Location,Date,Status,Reporter Name,Student ID,Contact Info,Description,Additional Info");

            for (int i = 0; i < reports.size(); i++) {
                ItemReport r = reports.get(i);
                String extra = "";
                if (r instanceof LostItem) {
                    extra = ((LostItem) r).getOwnerNote();
                } else if (r instanceof FoundItem) {
                    extra = ((FoundItem) r).getCustodyLocation();
                }

                StringBuilder row = new StringBuilder();
                row.append(escapeCsv(r.getReportId())).append(',')
                        .append(escapeCsv(r.getTypeLabel())).append(',')
                        .append(escapeCsv(r.getItemName())).append(',')
                        .append(escapeCsv(r.getCategory())).append(',')
                        .append(escapeCsv(r.getLocation())).append(',')
                        .append(escapeCsv(r.getReportDate())).append(',')
                        .append(escapeCsv(r.getStatus())).append(',')
                        .append(escapeCsv(r.getReporterName())).append(',')
                        .append(escapeCsv(r.getStudentId())).append(',')
                        .append(escapeCsv(r.getContactInfo())).append(',')
                        .append(escapeCsv(r.getDescription())).append(',')
                        .append(escapeCsv(extra));
                writer.println(row.toString());
            }
        } catch (IOException | SecurityException ex) {
            throw new DataStorageException("Failed to export CSV: " + ex.getMessage(), ex);
        }
    }

    /**
     * Exports a list of ItemReport objects to the specified CSV file.
     *
     * @param reports    Reports to export
     * @param targetFile Destination CSV file
     * @return true if export succeeded
     */
    public static boolean exportReportsToCsv(List<ItemReport> reports, File targetFile) {
        try {
            exportReportsToCsvChecked(reports, targetFile);
            return true;
        } catch (CampusSystemException ex) {
            lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Escapes a single CSV field following RFC 4180 rules.
     */
    public static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.replace("\r\n", " ").replace("\n", " ").replace("\r", " ");
        boolean needsQuotes = normalized.contains(",") || normalized.contains("\"");
        if (needsQuotes) {
            return "\"" + normalized.replace("\"", "\"\"") + "\"";
        }
        return normalized;
    }

    public static String getLastErrorMessage() {
        return lastErrorMessage;
    }
}

