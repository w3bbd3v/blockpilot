package com.blockpilot.server.blockclock;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * What's drawn around the text: a label pair in place of the leftmost digit (top over bottom), which
 * leaves one fewer cell for the value, and tiny type that takes no cells: a description along the
 * top left, wrapping between words about 16 characters a cell, and a short note at the bottom right.
 * <p>
 * Build one from {@link #NONE} or {@link #pair}, then add tiny text with {@link #withDescription} and
 * {@link #withNote}: {@code Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price")}.
 * Blank parts count as absent, so values straight from a request can be passed as they are.
 */
public record Decoration(String pairTop, String pairBottom, String description, String note) {

    public static final Decoration NONE = new Decoration(null, null, null, null);
    public static final int MAX_DESCRIPTION = 100;
    /** One cell's width: the note has only been seen in the last cell. */
    public static final int MAX_NOTE = 16;

    private static final Pattern PAIR_PART = Pattern.compile("[A-Z0-9]{1,4}");

    public Decoration {
        pairTop = upperCaseOrNull(pairTop);
        pairBottom = upperCaseOrNull(pairBottom);
        description = strippedOrNull(description);
        note = strippedOrNull(note);

        if (pairBottom != null && pairTop == null) {
            throw new InvalidDecorationException("A bottom label needs a top label");
        }
        requirePairPart(pairTop, "Top label");
        requirePairPart(pairBottom, "Bottom label");
        requireTinyText(description, "Description", MAX_DESCRIPTION);
        requireTinyText(note, "Note", MAX_NOTE);
    }

    /** A label pair, top over bottom; the bottom label is optional. */
    public static Decoration pair(String top, String bottom) {
        return new Decoration(top, bottom, null, null);
    }

    public Decoration withDescription(String description) {
        return new Decoration(pairTop, pairBottom, description, note);
    }

    public Decoration withNote(String note) {
        return new Decoration(pairTop, pairBottom, description, note);
    }

    boolean hasPair() {
        return pairTop != null;
    }

    public int freeCells() {
        return pairTop != null ? DisplayText.CELLS - 1 : DisplayText.CELLS;
    }

    /** Unlike the path, the device decodes query values, so the tiny text is URL-encoded. */
    String queryString() {
        List<String> parameters = new ArrayList<>();
        if (pairTop != null) {
            parameters.add("pair=" + pairTop + (pairBottom != null ? "/" + pairBottom : ""));
        }
        if (description != null) {
            parameters.add("tl=" + URLEncoder.encode(description, StandardCharsets.UTF_8));
        }
        if (note != null) {
            parameters.add("br=" + URLEncoder.encode(note, StandardCharsets.UTF_8));
        }
        return parameters.isEmpty() ? "" : "?" + String.join("&", parameters);
    }

    private static void requirePairPart(String value, String label) {
        if (value != null && !PAIR_PART.matcher(value).matches()) {
            throw new InvalidDecorationException(label + " must be 1 to 4 letters or digits");
        }
    }

    private static void requireTinyText(String text, String name, int maxLength) {
        if (text == null) {
            return;
        }
        if (!text.chars().allMatch(c -> c >= ' ' && c <= '~')) {
            throw new InvalidDecorationException(name + " can only use plain letters, numbers, spaces and symbols");
        }
        if (text.length() > maxLength) {
            throw new InvalidDecorationException(name + " must be at most " + maxLength + " characters");
        }
    }

    private static String strippedOrNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static String upperCaseOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
