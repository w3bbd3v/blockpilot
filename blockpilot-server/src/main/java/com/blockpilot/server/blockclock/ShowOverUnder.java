package com.blockpilot.server.blockclock;

public record ShowOverUnder(OverUnderText text) implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/ou_text/" + text.position().index() + "/" + text.over() + "/" + text.under();
    }

    /** It returned 200 straight after a show/text on firmware 1.2.3, so it isn't display-limited. */
    @Override
    public RateLimit rateLimit() {
        return RateLimit.NONE;
    }
}
