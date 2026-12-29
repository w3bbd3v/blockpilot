package com.blockpilot.server.datasource;

/** How a number's cents are shown; each style lays numbers out with its own {@link NumberLayout} (Strategy). */
public enum CentsStyle {
    /** Decimals that fit, without trailing zeros: 157.10 shows as 157.1. */
    TRIM(new FittedNumberLayout(0)),
    /** Two decimals whenever they fit: 157.1 shows as 157.10. */
    ALWAYS(new FittedNumberLayout(2)),
    /** Like the BlockClock's own prices: the whole part in the big cells, ".90" small at the top of the last cell. */
    SMALL(new SmallCentsLayout());

    private final NumberLayout layout;

    CentsStyle(NumberLayout layout) {
        this.layout = layout;
    }

    NumberLayout layout() {
        return layout;
    }
}
