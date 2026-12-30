package com.blockpilot.server.blockclock;

/**
 * Shows one of the clock's own data feeds. An unknown tag fails with 404 but still clears the
 * display to "-------" and counts against the rate limit; {@link PickListedTag} checks the tag first.
 */
public record PickTag(DataTag tag) implements BlockClockCommand<Void> {

    @Override
    public String path() {
        return "/api/pick/" + tag.value();
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.DISPLAY;
    }
}
