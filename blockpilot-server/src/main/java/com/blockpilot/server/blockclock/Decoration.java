package com.blockpilot.server.blockclock;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * What's drawn around the text: a label pair in place of the leftmost digit (top over bottom), which
 * leaves one fewer cell for the value, and a description in tiny type along the top left. The
 * description wraps between words from cell to cell, about 16 characters a cell, and takes no cells.
 */
public record Decoration(String pairTop, String pairBottom, String description) {

    public static final Decoration NONE = new Decoration(null, null, null);
    public static final int MAX_DESCRIPTION = 100;

    private static final Pattern PAIR_PART = Pattern.compile("[A-Z0-9]{1,4}");

    public Decoration {
        pairTop = upperCaseOrNull(pairTop);
        pairBottom = upperCaseOrNull(pairBottom);
        description = description == null || description.isBlank() ? null : description.strip();

        if (pairBottom != null && pairTop == null) {
            throw new InvalidDecorationException("A bottom label needs a top label");
        }
        requirePairPart(pairTop, "Top label");
        requirePairPart(pairBottom, "Bottom label");
        requireDescription(description);
    }

    public Decoration(String pairTop, String pairBottom) {
        this(pairTop, pairBottom, null);
    }

    boolean hasPair() {
        return pairTop != null;
    }

    public int freeCells() {
        return pairTop != null ? DisplayText.CELLS - 1 : DisplayText.CELLS;
    }

    /** Unlike the path, the device decodes query values, so the description is URL-encoded. */
    String queryString() {
        List<String> parameters = new ArrayList<>();
        if (pairTop != null) {
            parameters.add("pair=" + pairTop + (pairBottom != null ? "/" + pairBottom : ""));
        }
        if (description != null) {
            parameters.add("tl=" + URLEncoder.encode(description, StandardCharsets.UTF_8));
        }
        return parameters.isEmpty() ? "" : "?" + String.join("&", parameters);
    }

    private static void requirePairPart(String value, String label) {
        if (value != null && !PAIR_PART.matcher(value).matches()) {
            throw new InvalidDecorationException(label + " must be 1 to 4 letters or digits");
        }
    }

    private static void requireDescription(String description) {
        if (description == null) {
            return;
        }
        if (!description.chars().allMatch(c -> c >= ' ' && c <= '~')) {
            throw new InvalidDecorationException("Description can only use plain letters, numbers, spaces and symbols");
        }
        if (description.length() > MAX_DESCRIPTION) {
            throw new InvalidDecorationException("Description must be at most " + MAX_DESCRIPTION + " characters");
        }
    }

    private static String upperCaseOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
