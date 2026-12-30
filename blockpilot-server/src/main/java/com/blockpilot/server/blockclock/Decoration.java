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
 * top left, wrapping between words about 16 characters a cell (whatever wraps past the last cell isn't
 * drawn, so it must fit), and a short note at the bottom right.
 * <p>
 * Build one from {@link #NONE} or {@link #pair}, then add tiny text with {@link #withDescription} and
 * {@link #withNote}: {@code Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price")}.
 * Blank parts count as absent, so values straight from a request can be passed as they are.
 */
public record Decoration(String pairTop, String pairBottom, String description, String note) {

    public static final Decoration NONE = new Decoration(null, null, null, null);
    /** How many characters of the description the clock fits over one cell. */
    public static final int DESCRIPTION_CHARS_PER_CELL = 16;
    /** One cell's width: the note has only been seen in the last cell. */
    public static final int MAX_NOTE = 16;
    /** The longest top or bottom label the pair's half-height cell fits. */
    public static final int MAX_PAIR_LABEL = 4;

    private static final Pattern PAIR_PART = Pattern.compile("[A-Z0-9]{1," + MAX_PAIR_LABEL + "}");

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
        requirePlainText(description, "Description");
        requireDescriptionFits(description);
        requirePlainText(note, "Note");
        if (note != null && note.length() > MAX_NOTE) {
            throw new InvalidDecorationException("Note must be at most " + MAX_NOTE + " characters");
        }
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
            throw new InvalidDecorationException(label + " must be 1 to " + MAX_PAIR_LABEL + " letters or digits");
        }
    }

    private static void requirePlainText(String text, String name) {
        if (text != null && !text.chars().allMatch(c -> c >= ' ' && c <= '~')) {
            throw new InvalidDecorationException(name + " can only use plain letters, numbers, spaces and symbols");
        }
    }

    /** The clock drops whatever wraps past the last cell, so a description has to fit them all. */
    private static void requireDescriptionFits(String description) {
        if (description == null) {
            return;
        }
        List<String> lines = descriptionLines(description);
        if (lines.size() > DisplayText.CELLS) {
            String lastShown = lines.get(DisplayText.CELLS - 1);
            throw new InvalidDecorationException("Description must fit the clock's " + DisplayText.CELLS
                + " cells, about " + DESCRIPTION_CHARS_PER_CELL + " characters each: it would be cut off after \""
                + lastShown.substring(lastShown.lastIndexOf(' ') + 1) + "\"");
        }
    }

    /**
     * The description as the clock draws it: one line over each cell, left to right, breaking between
     * words, with a word too long for a cell cut. "Coinbase ETH-USD Spot" is "Coinbase ETH-USD", "Spot".
     */
    static List<String> descriptionLines(String description) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : description.strip().split("\\s+")) {
            for (int start = 0; start < word.length(); start += DESCRIPTION_CHARS_PER_CELL) {
                String piece = word.substring(start, Math.min(word.length(), start + DESCRIPTION_CHARS_PER_CELL));
                if (line.isEmpty()) {
                    line.append(piece);
                } else if (line.length() + 1 + piece.length() <= DESCRIPTION_CHARS_PER_CELL) {
                    line.append(' ').append(piece);
                } else {
                    lines.add(line.toString());
                    line = new StringBuilder(piece);
                }
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    private static String strippedOrNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static String upperCaseOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
