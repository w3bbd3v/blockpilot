package com.blockpilot.server.blockclock;

/**
 * One call to the BlockClock's HTTP API (Command): where it goes, which rate limit it counts
 * against, and what its reply means.
 *
 * @param <R> what the reply is read as; {@code Void} for commands whose reply only says "done"
 */
public interface BlockClockCommand<R> extends BlockClockAction {

    /** The request path, sent exactly as written: the device shows paths literally. */
    String path();

    RateLimit rateLimit();

    default R readReply(String body) {
        return null;
    }

    @Override
    default void runOn(BlockClockClient client) {
        client.execute(this);
    }
}
