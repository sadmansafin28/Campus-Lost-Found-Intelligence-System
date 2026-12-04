package campuslostfound;

/**
 * Stores the result of comparing one Lost report and one Found report,
 * including their individual score components and total matching percentage.
 *
 * Implements Comparable so match results can be sorted easily from highest
 * to lowest percentage.
 */
public class MatchResult implements Comparable<MatchResult> {

    private ItemReport lostReport;
    private ItemReport foundReport;
    private double categoryScore;
    private double itemNameScore;
    private double descriptionScore;
    private double locationScore;
    private double matchPercentage;

    /**
     * Default constructor.
     */
    public MatchResult() {
        this.lostReport = null;
        this.foundReport = null;
        this.categoryScore = 0.0;
        this.itemNameScore = 0.0;
        this.descriptionScore = 0.0;
        this.locationScore = 0.0;
        this.matchPercentage = 0.0;
    }
      /**
     * Parameterized constructor taking both compared reports and total percentage.
     * Chains to the full constructor using this(...).
     */
    public MatchResult(ItemReport lostReport, ItemReport foundReport, double matchPercentage) {
        this(lostReport, foundReport, 0.0, 0.0, 0.0, 0.0);
        this.matchPercentage = Math.round(matchPercentage * 10.0) / 10.0;
    }

    /**
     * Full parameterized constructor initializing both reports and all four
     * scoring components, then computing the rounded total percentage.
     */
    public MatchResult(ItemReport lostReport, ItemReport foundReport,
                       double categoryScore, double itemNameScore,
                       double descriptionScore, double locationScore) {
        this.lostReport = lostReport;
        this.foundReport = foundReport;
        this.categoryScore = categoryScore;
        this.itemNameScore = itemNameScore;
        this.descriptionScore = descriptionScore;
        this.locationScore = locationScore;
        double total = categoryScore + itemNameScore + descriptionScore + locationScore;
        this.matchPercentage = Math.round(total * 10.0) / 10.0;
    }
    
     public ItemReport getLostReport() {
        return lostReport;
    }

    public ItemReport getFoundReport() {
        return foundReport;
    }

    public double getCategoryScore() {
        return categoryScore;
    }

    public double getItemNameScore() {
        return itemNameScore;
    }

    public double getDescriptionScore() {
        return descriptionScore;
    }

    public double getLocationScore() {
        return locationScore;
    }

    public double getMatchPercentage() {
        return matchPercentage;
    }
    
    /**
     * Returns formatted percentage string (e.g., "78.1%").
     */
    public String getFormattedPercentage() {
        return String.format("%.1f%%", matchPercentage);
    }

    /**
     * Returns a concise summary of how each criterion contributed to the match.
     */
    public String getScoreBreakdown() {
        return String.format("Cat:%.0f | Name:%.1f | Desc:%.1f | Loc:%.0f",
                categoryScore, itemNameScore, descriptionScore, locationScore);
    }
    
    /**
     * Sorts MatchResult objects in descending order (highest percentage first).
     */
    @Override
    public int compareTo(MatchResult other) {
        if (other == null) {
            return -1;
        }
        return Double.compare(other.matchPercentage, this.matchPercentage);
    }

    @Override
    public String toString() {
        String lostId = lostReport != null ? lostReport.getReportId() : "N/A";
        String foundId = foundReport != null ? foundReport.getReportId() : "N/A";
        return lostId + " <-> " + foundId + " (" + getFormattedPercentage() + ")";
    }
}




    
