package com.blockpilot.server.blockclock;

public class InvalidImageException extends InvalidBlockClockRequestException {

    public InvalidImageException(String message) {
        super(message);
    }
}
