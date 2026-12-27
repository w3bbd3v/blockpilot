package com.blockpilot.server.blockclock;

/**
 * Text the BlockClock can show. The device shows request paths literally: it decodes nothing,
 * so "%20" appears as three characters. Text is therefore sent unencoded, which is only safe
 * for printable ASCII without the characters that would change the URL's meaning.
 */
public record DisplayText(String value) {

    private static final String UNSUPPORTED_MESSAGE =
        "Text can only use plain letters, numbers, spaces and symbols other than / ? and #";

    public DisplayText {
        if (value == null || value.isBlank()) {
            throw new InvalidDisplayTextException("Text must not be blank");
        }
        if (!isSupported(value)) {
            throw new InvalidDisplayTextException(UNSUPPORTED_MESSAGE);
        }
    }

    public static boolean isSupported(String text) {
        return text.chars().allMatch(c -> c >= ' ' && c <= '~' && c != '/' && c != '?' && c != '#');
    }
}
