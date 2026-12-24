package com.blockpilot.server.blockclock;

/**
 * The BlockClock shows request paths literally: it decodes nothing, so "%20" appears
 * as three characters. Text is therefore sent unencoded, which is only safe for
 * printable ASCII without the characters that would change the URL's meaning.
 */
public final class BlockClockText {

    public static final String UNSUPPORTED_MESSAGE =
        "Text can only use plain letters, numbers, spaces and symbols other than / ? and #";

    private BlockClockText() {
    }

    public static boolean isSupported(String text) {
        return text.chars().allMatch(c -> c >= ' ' && c <= '~' && c != '/' && c != '?' && c != '#');
    }
}
