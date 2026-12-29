package com.blockpilot.server.blockclock;

public record FlashLights() implements BlockClockCommand<FlashResult> {

    @Override
    public String path() {
        return "/api/lights/flash";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.LIGHTS;
    }

    @Override
    public FlashResult readReply(String body) {
        return FlashResult.fromBody(body);
    }
}
