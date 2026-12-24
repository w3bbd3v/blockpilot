package com.blockpilot.server.blockclock;

public class BlockClockException extends RuntimeException {

    public BlockClockException(String message) {
        super(message);
    }

    public BlockClockException(String message, Throwable cause) {
        super(message, cause);
    }
}
