package com.blockpilot.server.blockclock;

/**
 * Small text drawn over and under each other in one cell, numbered 0 (far left) to 6 (far right).
 * Either part may be empty; the device fits about 4 characters in each, sometimes 5.
 */
public record OverUnderText(int position, String over, String under) {

    public static final int LAST_POSITION = DisplayText.CELLS - 1;

    private static final int MAX_LENGTH = 5;

    public OverUnderText {
        if (position < 0 || position > LAST_POSITION) {
            throw new InvalidDisplayTextException("Position must be between 0 and " + LAST_POSITION);
        }
        over = over == null ? "" : over;
        under = under == null ? "" : under;
        if (over.isEmpty() && under.isEmpty()) {
            throw new InvalidDisplayTextException("Over/under text must not be blank");
        }
        requireShort(over);
        requireShort(under);
    }

    private static void requireShort(String part) {
        if (part.length() > MAX_LENGTH || !DisplayText.isSupported(part)) {
            throw new InvalidDisplayTextException(
                "Over/under text must be up to " + MAX_LENGTH + " plain characters other than / ? and #");
        }
    }
}
