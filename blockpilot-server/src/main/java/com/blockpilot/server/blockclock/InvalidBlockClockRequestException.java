package com.blockpilot.server.blockclock;

/** Something the BlockClock can't be asked to do; reported to the caller as a 400 with this message. */
public class InvalidBlockClockRequestException extends RuntimeException {

    public InvalidBlockClockRequestException(String message) {
        super(message);
    }
}
