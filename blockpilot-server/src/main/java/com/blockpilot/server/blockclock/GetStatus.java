package com.blockpilot.server.blockclock;

/** Reads what the BlockClock is showing; it changes nothing, so it isn't rate limited. */
public record GetStatus() implements BlockClockCommand<BlockClockStatus> {

    @Override
    public String path() {
        return "/api/status";
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }

    @Override
    public BlockClockStatus readReply(String body) {
        return BlockClockStatus.fromJson(body);
    }
}
