package com.blockpilot.server.blockclock;

public class InvalidUpdateRateException extends InvalidBlockClockRequestException {

    public InvalidUpdateRateException(String message) {
        super(message);
    }
}
