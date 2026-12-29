package com.blockpilot.server.blockclock;

/** There is no power-up API: the BlockClock must then be switched on by hand. */
public record PowerDown() implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/action/powerdown";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }
}
