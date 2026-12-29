package com.blockpilot.server.blockclock;

public class InvalidDisplayTextException extends InvalidBlockClockRequestException {

    public InvalidDisplayTextException(String message) {
        super(message);
    }
}
