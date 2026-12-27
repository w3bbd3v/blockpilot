package com.blockpilot.server.blockclock;

/**
 * Text the BlockClock can show. The device shows request paths literally: it decodes nothing,
 * so "%20" appears as three characters. Text is therefore sent unencoded, which is only safe
 * for printable ASCII without the characters that would change the URL's meaning.
 * <p>
 * The display has {@value #CELLS} cells, and a "." is drawn in the same cell as the character
 * before it, so "1234.567" fits.
 */
public record DisplayText(String value) {

    public static final int CELLS = 7;

    private static final String UNSUPPORTED_MESSAGE =
        "Text can only use plain letters, numbers, spaces and symbols other than / ? and #";

    public DisplayText {
        if (value == null || value.isBlank()) {
            throw new InvalidDisplayTextException("Text must not be blank");
        }
        if (!isSupported(value)) {
            throw new InvalidDisplayTextException(UNSUPPORTED_MESSAGE);
        }
        if (cellsOf(value) > CELLS) {
            throw new InvalidDisplayTextException("Text must fit the BlockClock's " + CELLS + " cells");
        }
    }

    public int cells() {
        return cellsOf(value);
    }

    public DisplayText requireFits(Decoration decoration) {
        if (cells() > decoration.freeCells()) {
            throw new InvalidDisplayTextException(
                "Text must fit the " + decoration.freeCells() + " cells left beside the label");
        }
        return this;
    }

    private static int cellsOf(String text) {
        int cells = 0;
        for (int i = 0; i < text.length(); i++) {
            boolean sharesCell = text.charAt(i) == '.' && i > 0 && text.charAt(i - 1) != '.';
            if (!sharesCell) {
                cells++;
            }
        }
        return cells;
    }

    public static boolean isSupported(String text) {
        return text.chars().allMatch(c -> c >= ' ' && c <= '~' && c != '/' && c != '?' && c != '#');
    }
}
