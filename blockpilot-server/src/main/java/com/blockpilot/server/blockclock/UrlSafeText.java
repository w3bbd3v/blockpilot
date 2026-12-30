package com.blockpilot.server.blockclock;

/**
 * Whether text can go into a BlockClock request path as it is. The device shows paths literally: it
 * decodes nothing, so "%20" would appear as three characters. Text is therefore sent unencoded, which
 * is only safe for printable ASCII without the characters that change a URL's meaning: / ? and #.
 * Used for display text, colours, over/under text and currency symbols, which all travel in the path.
 */
public final class UrlSafeText {

    private UrlSafeText() {
    }

    public static boolean isSafe(String text) {
        return text.chars().allMatch(c -> c >= ' ' && c <= '~' && c != '/' && c != '?' && c != '#');
    }
}
