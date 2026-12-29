package com.blockpilot.server.blockclock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stands in front of the BlockClock (Protection Proxy). Once the device says it's busy and for how
 * long, later commands under the same {@link RateLimit} are refused here with the time left, rather
 * than sent: every caller shares one memory of the wait, and the device isn't hit while it's busy.
 * Only waits the device reported are used; nothing is predicted from our own timing.
 */
@Primary
@Component
public class RateLimitedBlockClockClient implements BlockClockClient {

    private static final Logger log = LoggerFactory.getLogger(RateLimitedBlockClockClient.class);

    private final BlockClockClient device;
    private final Clock clock;
    private final Map<RateLimit, Instant> busyUntil = new ConcurrentHashMap<>();

    @Autowired
    public RateLimitedBlockClockClient(HttpBlockClockClient device) {
        this(device, Clock.systemUTC());
    }

    RateLimitedBlockClockClient(BlockClockClient device, Clock clock) {
        this.device = device;
        this.clock = clock;
    }

    @Override
    public <R> R execute(BlockClockCommand<R> command) {
        RateLimit limit = command.rateLimit();
        refuseWhileBusy(limit, command);
        try {
            return device.execute(command);
        } catch (BlockClockBusyException busy) {
            if (limit != RateLimit.NONE) {
                busy.retryAfter().ifPresent(wait -> busyUntil.put(limit, clock.instant().plus(wait)));
            }
            throw busy;
        }
    }

    private void refuseWhileBusy(RateLimit limit, BlockClockCommand<?> command) {
        Instant until = busyUntil.get(limit);
        if (until == null) {
            return;
        }
        Duration left = Duration.between(clock.instant(), until);
        if (left.isNegative() || left.isZero()) {
            busyUntil.remove(limit, until);
            return;
        }
        Duration leftInWholeSeconds = Duration.ofSeconds((left.toMillis() + 999) / 1000);
        log.debug("Not sending \"{}\": {} updates are busy for {}s more", command.path(), limit, leftInWholeSeconds.toSeconds());
        throw new BlockClockBusyException(leftInWholeSeconds);
    }
}
