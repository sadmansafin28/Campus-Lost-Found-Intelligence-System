package campuslostfound;

import java.util.ArrayList;

/**
 * Strategy interface for matching Lost and Found item reports.
 * Demonstrates the Strategy Design Pattern and Interface Polymorphism.
 */
public interface MatchStrategy {

    /**
     * Finds ranked potential matches for a single target report.
     */
    ArrayList<MatchResult> findMatches(ItemReport targetReport, ArrayList<ItemReport> allReports);

    /**
     * Scans all active Lost and Found reports and returns ranked candidate pairs.
     */
    ArrayList<MatchResult> findAllMatches(ArrayList<ItemReport> allReports);

    /**
     * Calculates the detailed similarity result between a Lost and Found report pair.
     */
    MatchResult calculateMatch(ItemReport first, ItemReport second);
}
