package com.blockpilot.server.blockclock;

/** Redraws the current data tag; the way back from a failed {@link PickTag}. */
public record Redraw() implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/pick/redraw";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.DISPLAY;
    }
}
