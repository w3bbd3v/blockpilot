package com.blockpilot.server.blockclock;

public record ShowImage(ImagePlacement placement) implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/image/" + placement.position().index() + "/" + placement.image().apiName();
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.DISPLAY;
    }
}
