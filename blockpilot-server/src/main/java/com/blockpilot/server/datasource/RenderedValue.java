package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.DisplayText;

/** A value ready for the BlockClock: its text, and its cents (".90") when they go small in the last cell. */
record RenderedValue(DisplayText text, String smallCents) {

    static RenderedValue of(DisplayText text) {
        return new RenderedValue(text, null);
    }

    boolean hasSmallCents() {
        return smallCents != null;
    }
}
