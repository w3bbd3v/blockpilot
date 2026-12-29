package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockAction;
import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.CommandSequence;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.OverUnderText;
import com.blockpilot.server.blockclock.ShowOverUnder;
import com.blockpilot.server.blockclock.ShowText;

/** A value ready for the BlockClock: its text, and its cents (".90") when they go small in the last cell. */
record RenderedValue(DisplayText text, String smallCents) {

    static RenderedValue of(DisplayText text) {
        return new RenderedValue(text, null);
    }

    boolean hasSmallCents() {
        return smallCents != null;
    }

    /** The text first, then the cents: showing text redraws every cell, the last one included. */
    BlockClockAction toAction(Decoration decoration) {
        ShowText showText = new ShowText(text, decoration);
        if (!hasSmallCents()) {
            return showText;
        }
        return CommandSequence.of(showText, new ShowOverUnder(new OverUnderText(CellPosition.LAST, smallCents, "")));
    }
}
