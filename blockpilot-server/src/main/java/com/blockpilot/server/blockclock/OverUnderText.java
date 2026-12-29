package com.blockpilot.server.blockclock;

/**
 * Small text drawn over and under each other in one cell.
 * Either part may be empty; the device fits about 4 characters in each, sometimes 5.
 */
public record OverUnderText(CellPosition position, String over, String under) {

    private static final int MAX_LENGTH = 5;

    public OverUnderText {
        CellPosition.required(position);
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
