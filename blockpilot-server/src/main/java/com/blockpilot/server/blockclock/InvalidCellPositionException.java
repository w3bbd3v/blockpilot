package com.blockpilot.server.blockclock;

public class InvalidCellPositionException extends InvalidBlockClockRequestException {

    public InvalidCellPositionException(String message) {
        super(message);
    }
}
