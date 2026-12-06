package campuslostfound;


import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;

// compares a LOST and a FOUND report and gives a match score out of 100
// category 35 + item name 40 + description 15 + location 10
// a total of 50 or more counts as a potential match
public class MatchEngine {
    public static final double MATCH_THRESHOLD = 50.0;
    public static final double MAX_CATEGORY_SCORE = 35.0;
    public static final double MAX_ITEM_NAME_SCORE = 40.0;
    public static final double MAX_DESCRIPTION_SCORE = 15.0;
    public static final double MAX_LOCATION_SCORE = 10.0;

    // common words will ignore
    private static final Set<String> STOP_WORDS =
            new HashSet<String>(Arrays.asList(
                    "a", "an", "the", "and", "or", "with",
                    "without", "in", "on", "at", "to",
                    "for", "of", "by", "from", "near",
                    "around", "is", "was", "are", "were",
                    "it", "its", "this", "that", "my",
                    "inside", "outside", "very"
            ));

    // similar words
    private static final String[][] SYNONYMS = {
            {"phone", "mobile", "smartphone", "cellphone"},
            {"bag", "backpack"},
            {"wallet", "purse"},
            {"earphone", "headphone", "earbuds"},
            {"pendrive", "flashdrive"},
            {"bottle", "flask"},
            {"notebook", "khata"},
            {"umbrella", "chata"},
            {"key", "chabi"},
            {"watch", "wristwatch"}
    };

    private ReportManager reportManager;

    public MatchEngine() {
        this.reportManager = null;
    }

    public MatchEngine(ReportManager reportManager) {
        this.reportManager = reportManager;
    }

    // makes text lowercase, removes symbols and extra spaces
    private String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        return text.toLowerCase()
                .replaceAll("[^\\p{L}\\p{M}\\p{N}\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private Set<String> extractWords(String normalizedText, boolean filterStopWords) {
        Set<String> words = new HashSet<String>();
        if (normalizedText.isEmpty()) {
            return words;
        }

        for (String token : normalizedText.split("\\s+")) {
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

    private boolean isPartialPhraseMatch(String text1, String text2) {
        return (" " + text1 + " ").contains(" " + text2 + " ")
                || (" " + text2 + " ").contains(" " + text1 + " ");
    }

    // changes synonyms to the main word (mobile -> phone) and removes repeated words
    private String applySynonyms(String text) {
        String result = "";
        String previous = "";
        for (String word : text.split(" ")) {
            String mainWord = word;
            for (String[] group : SYNONYMS) {
                if (Arrays.asList(group).contains(word)) {
                    mainWord = group[0];
                }
            }
            if (!mainWord.equals(previous)) {
                result = result + mainWord + " ";
            }
            previous = mainWord;
        }
        return result.trim();
    }

    // same word, or only one extra letter (phone/phones)
    private boolean isSimilarWord(String first, String second) {
        if (first.equals(second)) {
            return true;
        }
        if (first.matches(".*\\d.*") || second.matches(".*\\d.*")) {
            return false;
        }
        if (first.length() < 5 || second.length() < 5 || Math.abs(first.length() - second.length()) > 1) {
            return false;
        }
        int i = 0;
        while (i < first.length() && i < second.length() && first.charAt(i) == second.charAt(i)) {
            i++;
        }
        String rest1 = first.substring(i);
        String rest2 = second.substring(i);
        if (rest1.length() > rest2.length()) {
            return rest1.substring(1).equals(rest2);
        }
        if (rest2.length() > rest1.length()) {
            return rest2.substring(1).equals(rest1);
        }
        // same length but different letter (black/block) = not similar
        return false;
    }

    // similarity from 0.0 to 1.0 = common words / all different words
    private double calculateJaccardSimilarity(Set<String> set1, Set<String> set2) {
        if (set1.isEmpty() || set2.isEmpty()) {
            return 0.0;
        }
        // copy of set2, so each word can be matched only once
        Set<String> remaining = new HashSet<String>(set2);
        int common = 0;
        for (String word : set1) {
            for (String other : remaining) {
                if (isSimilarWord(word, other)) {
                    remaining.remove(other);
                    common++;
                    break;
                }
            }
        }

        return (double) common / (set1.size() + set2.size() - common);
    }

    public double calculateCategoryScore(String category1, String category2) {
        String c1 = normalizeText(category1);
        String c2 = normalizeText(category2);
        if (!c1.isEmpty() && c1.equals(c2)) {
            return MAX_CATEGORY_SCORE;
        }
        return 0.0;
    }

    private boolean isAccessory(String name) {
        for (String word : name.split(" ")) {
            if (word.equals("charger") || word.equals("cover") || word.equals("case") || word.equals("cable")) {
                return true;
            }
        }
        return false;
    }

    public double calculateItemNameScore(String name1, String name2) {
        String n1 = applySynonyms(normalizeText(name1));
        String n2 = applySynonyms(normalizeText(name2));
        if (n1.isEmpty() || n2.isEmpty()) {
            return 0.0;
        }
        if (isAccessory(n1) != isAccessory(n2)) {
            return 0.0;
        }
        // exact match = 40, one name inside the other = 30, else by word similarity
        if (n1.equals(n2)) {
            return MAX_ITEM_NAME_SCORE;
        }
        if (isPartialPhraseMatch(n1, n2)) {
            return 30.0;
        }
        return calculateJaccardSimilarity(extractWords(n1, false), extractWords(n2, false)) * MAX_ITEM_NAME_SCORE;
    }

    public double calculateDescriptionScore(String desc1, String desc2) {
        Set<String> words1 = extractWords(applySynonyms(normalizeText(desc1)), true);
        Set<String> words2 = extractWords(applySynonyms(normalizeText(desc2)), true);
        return calculateJaccardSimilarity(words1, words2) * MAX_DESCRIPTION_SCORE;
    }

    public double calculateLocationScore(String loc1, String loc2) {
        String place1 = normalizeText(loc1);
        String place2 = normalizeText(loc2);
        if (place1.isEmpty() || place2.isEmpty()) {
            return 0.0;
        }
        if (place1.equals(place2)) {
            return MAX_LOCATION_SCORE;
        }
        // same place = 10, one place inside the other = 7
        if (isPartialPhraseMatch(place1, place2)) {
            return 7.0;
        }
        return 0.0;
    }


    //all calculations
    public MatchResult calculateMatch(ItemReport first, ItemReport second) {
        ItemReport lostReport = "LOST".equalsIgnoreCase(first.getTypeLabel()) ? first : second;
        ItemReport foundReport = "FOUND".equalsIgnoreCase(first.getTypeLabel()) ? first : second;

        double categoryScore = calculateCategoryScore(lostReport.getCategory(), foundReport.getCategory());

        double itemNameScore = calculateItemNameScore(lostReport.getItemName(), foundReport.getItemName());

        double descriptionScore = calculateDescriptionScore(lostReport.getDescription(), foundReport.getDescription());

        double locationScore = calculateLocationScore(lostReport.getLocation(), foundReport.getLocation());

        return new MatchResult(lostReport, foundReport, categoryScore, itemNameScore, descriptionScore, locationScore);

    }


    // match whenever name score > 0, total >= 50, and the date makes sense
    private boolean isPotentialMatch(MatchResult result) {
        return result.getItemNameScore() > 0 && result.getMatchPercentage() >= MATCH_THRESHOLD && isDatePossible(result.getLostReport(), result.getFoundReport());
    }

    // nothing can be found before we lost it
    private boolean isDatePossible(ItemReport lost, ItemReport found) {
        String lostDate = lost.getReportDate();
        String foundDate = found.getReportDate();
        // if a date is missing, skips the date check
        // date compare works only for yyyy-MM-dd format
        if (lostDate == null || foundDate == null) {
            return true;
        }
        return lostDate.isEmpty() || foundDate.isEmpty() || foundDate.compareTo(lostDate) >= 0;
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
// skip empty, resolved, and same-type reports
        for (ItemReport candidate : allReports) {
            if (candidate == null || candidate.isResolved() || targetReport.getTypeLabel().equalsIgnoreCase(candidate.getTypeLabel())) {
                continue;
            }

            MatchResult result = calculateMatch(targetReport, candidate);
            if (isPotentialMatch(result)) {
                matches.add(result);
            }
        }
        Collections.sort(matches);
        return matches;
    }

    // finds matches for every unresolved LOST report
    public ArrayList<MatchResult> findAllMatches(ArrayList<ItemReport> allReports) {
        ArrayList<MatchResult> matches = new ArrayList<MatchResult>();
        if (allReports == null) {
            return matches;
        }
        for (ItemReport report : allReports) {
            if (report != null && !report.isResolved() && "LOST".equalsIgnoreCase(report.getTypeLabel())) {
                matches.addAll(findMatches(report, allReports));
            }
        }
        Collections.sort(matches);
        return matches;
    }

}

