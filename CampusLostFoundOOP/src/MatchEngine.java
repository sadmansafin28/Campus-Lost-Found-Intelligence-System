
package campuslostfound;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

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
            {"pendrive", "flashdrive"}
    };

    private ReportManager reportManager;

    public MatchEngine() {
        this.reportManager = null;
    }

    public MatchEngine(ReportManager reportManager) {
        this.reportManager = reportManager;
    }
private String normalizeText(String text){
        if(text == null){
            return "";
        }
        return text.toLowerCase()
                .replaceAll("[^\\p{L}\\p{M}\\p{N}\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private Set<String> extractWords(String normalizedText, boolean filterStopWords){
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
}
