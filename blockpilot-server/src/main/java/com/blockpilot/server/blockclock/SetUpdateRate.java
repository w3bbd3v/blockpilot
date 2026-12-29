package com.blockpilot.server.blockclock;

/** Sets how often the BlockClock refreshes its own data; this also undoes a pause. */
public record SetUpdateRate(UpdateRate rate) implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/action/update?rate=" + rate.minutes();
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }
}
