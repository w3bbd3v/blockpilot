package com.blockpilot.server.blockclock;

/** Undoes a pause at the BlockClock's current update rate. */
public record ResumeUpdates() implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/action/update";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }
}
