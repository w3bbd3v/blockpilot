package com.blockpilot.server.blockclock;

public class InvalidDataTagException extends InvalidBlockClockRequestException {

    public InvalidDataTagException(String message) {
        super(message);
    }
}
