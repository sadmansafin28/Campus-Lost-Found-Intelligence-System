package campuslostfound;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MatchEngine {

    public static final double MATCH_THRESHOLD = 50.0;
    public static final double MAX_CATEGORY_SCORE = 35.0;
    public static final double MAX_ITEM_NAME_SCORE = 40.0;
    public static final double MAX_DESCRIPTION_SCORE = 15.0;
    public static final double MAX_LOCATION_SCORE = 10.0;

    private static final Set<String> STOP_WORDS = new HashSet<String>(Arrays.asList(
            "a", "an", "the", "and", "or", "with", "without", "in", "on", "at",
            "to", "for", "of", "by", "from", "near", "around", "is", "was", "are",
            "were", "it", "its", "this", "that", "my", "inside", "outside", "very"
    ));

    private ReportManager reportManager;

    public MatchEngine() {
        this.reportManager = null;
    }

    public MatchEngine(ReportManager reportManager) {
        this.reportManager = reportManager;
    }

    public ArrayList<MatchResult> findMatches(ItemReport targetReport) {
        if (reportManager == null) {
            return new ArrayList<MatchResult>();
        }
        return findMatches(targetReport, reportManager.getAllReports());
    }

    public ArrayList<MatchResult> findMatches(ItemReport targetReport, ArrayList<ItemReport> allReports) {
        ArrayList<MatchResult> matches = new ArrayList<MatchResult>();

        if (targetReport == null || allReports == null || targetReport.isResolved()) {
            return matches;
        }

        String targetType = targetReport.getTypeLabel();

        for (int i = 0; i < allReports.size(); i++) {
            ItemReport candidate = allReports.get(i);
            if (candidate == null || candidate.isResolved()) {
                continue;
            }

            if (targetType.equalsIgnoreCase(candidate.getTypeLabel())) {
                continue;
            }

            MatchResult result = calculateMatch(targetReport, candidate);
            if (result.getMatchPercentage() >= MATCH_THRESHOLD) {
                matches.add(result);
            }
        }

        Collections.sort(matches);
        return matches;
    }

    public ArrayList<MatchResult> findAllMatches(ArrayList<ItemReport> allReports) {
        ArrayList<MatchResult> matches = new ArrayList<MatchResult>();
        if (allReports == null) {
            return matches;
        }

        ArrayList<ItemReport> activeLost = new ArrayList<ItemReport>();
        ArrayList<ItemReport> activeFound = new ArrayList<ItemReport>();

        for (int i = 0; i < allReports.size(); i++) {
            ItemReport report = allReports.get(i);
            if (report == null || report.isResolved()) {
                continue;
            }
            if ("LOST".equalsIgnoreCase(report.getTypeLabel())) {
                activeLost.add(report);
            } else if ("FOUND".equalsIgnoreCase(report.getTypeLabel())) {
                activeFound.add(report);
            }
        }

        for (int i = 0; i < activeLost.size(); i++) {
            for (int j = 0; j < activeFound.size(); j++) {
                MatchResult result = calculateMatch(activeLost.get(i), activeFound.get(j));
                if (result.getMatchPercentage() >= MATCH_THRESHOLD) {
                    matches.add(result);
                }
            }
        }

        Collections.sort(matches);
        return matches;
    }

    public MatchResult calculateMatch(ItemReport first, ItemReport second) {
        ItemReport lostReport = "LOST".equalsIgnoreCase(first.getTypeLabel()) ? first : second;
        ItemReport foundReport = "FOUND".equalsIgnoreCase(first.getTypeLabel()) ? first : second;

        double categoryScore = calculateCategoryScore(lostReport.getCategory(), foundReport.getCategory());
        double itemNameScore = calculateItemNameScore(lostReport.getItemName(), foundReport.getItemName());
        double descriptionScore = calculateDescriptionScore(lostReport.getDescription(), foundReport.getDescription());
        double locationScore = calculateLocationScore(lostReport.getLocation(), foundReport.getLocation());

        return new MatchResult(lostReport, foundReport,
                categoryScore, itemNameScore, descriptionScore, locationScore);
    }

    public double calculateCategoryScore(String category1, String category2) {
        String c1 = normalizeText(category1);
        String c2 = normalizeText(category2);
        if (!c1.isEmpty() && c1.equals(c2)) {
            return MAX_CATEGORY_SCORE;
        }
        return 0.0;
    }

    public double calculateItemNameScore(String name1, String name2) {
        String n1 = normalizeText(name1);
        String n2 = normalizeText(name2);

        if (n1.isEmpty() || n2.isEmpty()) {
            return 0.0;
        }
        if (n1.equals(n2)) {
            return MAX_ITEM_NAME_SCORE;
        }
        if (isPartialPhraseMatch(n1, n2)) {
            return 30.0;
        }

        Set<String> words1 = extractWords(n1, false);
        Set<String> words2 = extractWords(n2, false);
        double overlapRatio = calculateJaccardSimilarity(words1, words2);
        return overlapRatio * MAX_ITEM_NAME_SCORE;
    }

    public double calculateDescriptionScore(String desc1, String desc2) {
        Set<String> words1 = extractWords(normalizeText(desc1), true);
        Set<String> words2 = extractWords(normalizeText(desc2), true);
        double overlapRatio = calculateJaccardSimilarity(words1, words2);
        return overlapRatio * MAX_DESCRIPTION_SCORE;
    }

    public double calculateLocationScore(String loc1, String loc2) {
        String l1 = normalizeText(loc1);
        String l2 = normalizeText(loc2);

        if (l1.isEmpty() || l2.isEmpty()) {
            return 0.0;
        }
        if (l1.equals(l2)) {
            return MAX_LOCATION_SCORE;
        }
        if (isPartialPhraseMatch(l1, l2)) {
            return 7.0;
        }
        return 0.0;
    }

    private boolean isPartialPhraseMatch(String text1, String text2) {
        if ((" " + text1 + " ").contains(" " + text2 + " ")
                || (" " + text2 + " ").contains(" " + text1 + " ")) {
            return true;
        }
        return text1.length() >= 3 && text2.length() >= 3
                && (text1.contains(text2) || text2.contains(text1));
    }

    private String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        return text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private Set<String> extractWords(String normalizedText, boolean filterStopWords) {
        Set<String> words = new HashSet<String>();
        if (normalizedText.isEmpty()) {
            return words;
        }

        String[] tokens = normalizedText.split("\\s+");
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i].trim();
            if (token.isEmpty()) {
                continue;
            }
            if (filterStopWords && STOP_WORDS.contains(token)) {
                continue;
            }
            words.add(token);
        }
        return words;
    }

    private double calculateJaccardSimilarity(Set<String> set1, Set<String> set2) {
        if (set1.isEmpty() || set2.isEmpty()) {
            return 0.0;
        }

        int intersectionCount = 0;
        for (String word : set1) {
            if (set2.contains(word)) {
                intersectionCount++;
            }
        }

        int unionCount = set1.size() + set2.size() - intersectionCount;
        if (unionCount <= 0) {
            return 0.0;
        }
        return (double) intersectionCount / unionCount;
    }
}