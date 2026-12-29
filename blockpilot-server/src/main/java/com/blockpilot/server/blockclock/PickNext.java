package com.blockpilot.server.blockclock;

/** Moves on to the next data tag in the clock's programmed sequence. */
public record PickNext() implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/pick/next";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.DISPLAY;
    }
}
