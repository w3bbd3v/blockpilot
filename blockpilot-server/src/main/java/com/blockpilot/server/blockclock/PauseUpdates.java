package com.blockpilot.server.blockclock;

/** Stops the BlockClock refreshing its own data, so it changes only when sent something. */
public record PauseUpdates() implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/action/pause";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }
}
