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
