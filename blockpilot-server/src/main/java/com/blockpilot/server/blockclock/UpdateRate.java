package com.blockpilot.server.blockclock;

/** How often the BlockClock refreshes its own data. Setting a rate also undoes a pause. */
public record UpdateRate(Integer minutes) {

    public static final int MIN_MINUTES = 5;
    public static final int MAX_MINUTES = 60;

    public UpdateRate {
        if (minutes == null || minutes < MIN_MINUTES || minutes > MAX_MINUTES) {
            throw new InvalidUpdateRateException(
                "Update rate must be between " + MIN_MINUTES + " and " + MAX_MINUTES + " minutes");
        }
    }
}
