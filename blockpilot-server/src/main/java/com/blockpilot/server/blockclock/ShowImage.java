package com.blockpilot.server.blockclock;

public record ShowImage(ImagePlacement placement) implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/image/" + placement.position().index() + "/" + placement.image().apiName();
    }

    /** The BlockClock accepts images while text updates are rate limited (firmware 1.2.3). */
    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }
}
