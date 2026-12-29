package com.blockpilot.server.blockclock;

/** One of the display's cells, numbered 0 (far left) to 6 (far right) as the BlockClock API counts them. */
public record CellPosition(int index) {

    private static final int LAST_INDEX = DisplayText.CELLS - 1;
    private static final String RANGE_MESSAGE = "Position must be between 0 and " + LAST_INDEX;

    public static final CellPosition LAST = new CellPosition(LAST_INDEX);

    public CellPosition {
        if (index < 0 || index > LAST_INDEX) {
            throw new InvalidCellPositionException(RANGE_MESSAGE);
        }
    }

    /** For positions from requests, where the value may be missing. */
    public static CellPosition of(Integer index) {
        if (index == null) {
            throw new InvalidCellPositionException(RANGE_MESSAGE);
        }
        return new CellPosition(index);
    }

    static CellPosition required(CellPosition position) {
        if (position == null) {
            throw new InvalidCellPositionException(RANGE_MESSAGE);
        }
        return position;
    }
}
