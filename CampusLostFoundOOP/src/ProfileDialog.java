package campuslostfound;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parses the profile text ("Label : value" lines) for the UI. No Swing code. */
final class ProfileDataParser {

    /** Static helper class, no objects needed. */
    private ProfileDataParser() {
    }

    /** "Label : value" lines -> ordered map (keeps the original line order). */
    static Map<String, String> parseFields(String text) {
        Map<String, String> map = new LinkedHashMap<String, String>();

        // No text, nothing to parse
        if (text == null) {
            return map;
        }

        // Read line by line (works with \n and \r\n)
        for (String line : text.split("\\r?\\n")) {
            int idx = line.indexOf(':');

            // Skip lines that have no label before the colon
            if (idx <= 0) {
                continue;
            }

            // Left of ':' is the label, right of ':' is the value
            map.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
        }
        return map;
    }

    /** Value of the first label that ends with keyEnding (e.g. "ID"), else "". */
    static String firstMatch(Map<String, String> fields, String keyEnding) {
        for (Map.Entry<String, String> e : fields.entrySet()) {
            if (e.getKey().endsWith(keyEnding)) {
                return e.getValue();
            }
        }
        return "";
    }

    /** Permissions text -> one item per chip. Handles "Main (a, b)" and "a, b". */
    static List<String> splitPermissions(String raw) {
        List<String> out = new ArrayList<String>();
        int open = raw.indexOf('(');
        int close = raw.lastIndexOf(')');

        if (open > 0 && close > open) {
            // With brackets: text before '(' becomes the first chip
            out.add(capitalize(raw.substring(0, open).trim()));

            // Text inside ( ) is split by commas, one chip each
            for (String part : raw.substring(open + 1, close).split(",")) {
                if (!part.trim().isEmpty()) {
                    out.add(capitalize(part.trim()));
                }
            }
        } else {
            // Without brackets: plain comma list, one chip each
            for (String part : raw.split(",")) {
                if (!part.trim().isEmpty()) {
                    out.add(capitalize(part.trim()));
                }
            }
        }
        return out;
    }

    /** First letter uppercase: "manage logs" -> "Manage logs". */
    static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}