package java.io.Serializable;

/**
* Abstract base class representing a lost or found item report.
  *
  * Demonstrate
  * -Abstraction: Abstract class with abstract method getTypeLebel() and getDetailsText().
  * -Encapsulation: All feilds are private and accessed via public getters/setters.
  * - Serialisation: Implements Serialisation for local file presistance.
  */
public abstract class ItemReport implements Serializable {
   private static final long serialVersionUID = 1L;

  public static final String STATUS_ACTIVE = "Active";
   public static final String STATUS_RESOLVED = "Resolved";


   private String reportId;
  private String reporterName;
  private String studentId;
  private String contactInfo;
  private String itemName;
  private String category;
  private String description;
  private String location;
  private String reportDate;
  private String status;

/**
* Default constructor initializing safe default values.
  */
public ItemReport() {
  this.reportId = "";
  this.reportName = "";
this.studentId = "";
this.contactInfo = "";
this.itemName = "";
this.category = "Other";
this.description = "";
  this.location = "";
  this.reportDate = "";
this.status = 
  STATUS_ACTIVE;
}
  /**
  * Paremeterized constructor initializing all common report properties.
  *
  *@param repoortId
  Unique report identifier (e.g.,Lost-1001)
  * @param reportName Full name of the students submitting the report
  * @param studentId  University student Id
  * @param contactInfo Optional contact information (email or phone)
  * @param itemName Name/title of the item 
   * @param category     Item category
     * @param description Detailed description of the item
     * @param location Location where the item was lost or found
     * @param reportDate Date of incident in YYYY-MM-DD format
     * @param status Report status ("Active" or "Resolved")
     */
  public ItemReport(String reportId, String reportName, String studentId, 
                    String contactInfo, String itemName, String category, String description,
                    String location, String reportDate, String status) {

      this.reportId = safeTrim(reportId);
  this.reportName = safeTrim(reportName);
this.studentId = safeTrim(studentId);
this.contactInfo = safeTrim(contactInfo);
this.itemName = safeTrim(itemName);
this.category = safeTrim(category);
this.description = safeTrim(description);
  this.location = safeTrim(location);
  this.reportDate = safeTrim(reportDate);
setStatus(status);
  }

  /**
  * Constructor changing convenience constructor that defaultd satus to Active.
  */
  public ItemReport(String reportId, String reportName, String studentId, 
                    String contactInfo, String itemName, String category, String description,
                    String location, String reportDate) {
    this(reportId, reportName, studentId, contactInfo, itemName, category, description, location, 
         reportDate, STATUS_ACTIVE);
  }
  












  
