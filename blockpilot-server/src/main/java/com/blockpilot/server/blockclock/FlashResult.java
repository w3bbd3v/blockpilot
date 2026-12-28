package com.blockpilot.server.blockclock;

/**
 * The BlockClock answers a flash request with 200 either way; when its "Flash Lights When
 * Changing" setting is Off, the body says "Flashing disabled" and nothing happens.
 */
public enum FlashResult {
    FLASHED,
    DISABLED;

    static FlashResult fromBody(String body) {
        return body.contains("Flashing disabled") ? DISABLED : FLASHED;
    }
}
