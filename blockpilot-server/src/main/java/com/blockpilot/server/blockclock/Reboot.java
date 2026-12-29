package com.blockpilot.server.blockclock;

public record Reboot() implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/action/reboot";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }
}
