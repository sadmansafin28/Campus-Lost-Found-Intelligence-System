/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author SADMAN
 */
public class FoundItem {String reportId, String reporterName, String studentId,
                     String contactInfo, String itemName, String category,
                     String description, String foundLocation, String dateFound) {
        this(reportId, reporterName, studentId, contactInfo, itemName, category,
                description, foundLocation, dateFound, STATUS_ACTIVE,
                "Held by finder / Campus Lost & Found Desk");
    }

    public FoundItem(String reportId, String reporterName, String studentId,
                     String contactInfo, String itemName, String category,
                     String description, String foundLocation, String dateFound,
                     String status, String custodyLocation) {
        super(reportId, reporterName, studentId, contactInfo, itemName, category,
                description, foundLocation, dateFound, status);
        this.custodyLocation = safeTrim(custodyLocation).isEmpty()
                ? "Held by finder / Campus Lost & Found Desk" : safeTrim(custodyLocation);
    }

    public String getCustodyLocation() { return custodyLocation; }
    public void setCustodyLocation(String loc) { this.custodyLocation = safeTrim(loc); }

    @Override public String getTypeLabel() { return "FOUND"; }

    @Override
    public String getDetailsText() {
        String contact = getContactInfo().isEmpty() ? "Not provided" : getContactInfo();
        return "Report Type        : FOUND ITEM\n"
                + "Report ID          : " + getReportId() + "\n"
                + "Status             : " + getStatus() + "\n"
                + "----------------------------------------\n"
                + "Item Name          : " + getItemName() + "\n"
                + "Category           : " + getCategory() + "\n"
                + "Found Location     : " + getLocation() + "\n"
                + "Date Found         : " + getReportDate() + "\n"
                + "Description        : " + getDescription() + "\n"
                + "----------------------------------------\n"
                + "Found By           : " + getReporterName() + "\n"
                + "Student ID         : " + getStudentId() + "\n"
                + "Finder Contact     : " + contact + "\n"
                + "Current Custody    : " + custodyLocation;
    }
}
    
}
