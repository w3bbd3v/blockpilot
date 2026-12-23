package com.blockpilot.server.blockclock;

import java.time.Duration;
import java.util.Optional;

public class BlockClockBusyException extends RuntimeException {

    private final Duration retryAfter;

    public BlockClockBusyException(Duration retryAfter) {
        super(retryAfter == null
            ? "BlockClock is rate limiting requests"
            : "BlockClock is rate limiting requests; retry after " + retryAfter.toSeconds() + "s");
        this.retryAfter = retryAfter;
    }

    public Optional<Duration> retryAfter() {
        return Optional.ofNullable(retryAfter);
    }
}
