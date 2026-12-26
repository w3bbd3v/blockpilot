package com.blockpilot.server.blockclock;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A label pair drawn in place of the BlockClock's leftmost digit (top over bottom),
 * which leaves one fewer cell for the value.
 */
public record Decoration(String pairTop, String pairBottom) {

    public static final Decoration NONE = new Decoration(null, null);

    private static final int CELLS = 7;
    private static final Pattern PAIR_PART = Pattern.compile("[A-Z0-9]{1,4}");

    public Decoration {
        pairTop = upperCaseOrNull(pairTop);
        pairBottom = upperCaseOrNull(pairBottom);

        if (pairBottom != null && pairTop == null) {
            throw new IllegalArgumentException("A bottom label needs a top label");
        }
        requirePairPart(pairTop, "Top label");
        requirePairPart(pairBottom, "Bottom label");
    }

    boolean hasPair() {
        return pairTop != null;
    }

    public int freeCells() {
        return pairTop != null ? CELLS - 1 : CELLS;
    }

    String queryString() {
        if (pairTop == null) {
            return "";
        }
        return "?pair=" + pairTop + (pairBottom != null ? "/" + pairBottom : "");
    }

    private static void requirePairPart(String value, String label) {
        if (value != null && !PAIR_PART.matcher(value).matches()) {
            throw new IllegalArgumentException(label + " must be 1 to 4 letters or digits");
        }
    }

    private static String upperCaseOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
