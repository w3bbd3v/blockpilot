package com.blockpilot.server.blockclock;

/** Which of the BlockClock's rate limits a command counts against. */
public enum RateLimit {
    /** Display updates: one a minute (firmware 1.2.3). */
    DISPLAY,
    /** The lights are limited separately from the display. */
    LIGHTS,
    /** Not rate limited as far as we've seen. */
    NONE
}
