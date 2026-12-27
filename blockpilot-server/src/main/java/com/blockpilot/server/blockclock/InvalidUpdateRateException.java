package com.blockpilot.server.blockclock;

public class InvalidUpdateRateException extends RuntimeException {

    public InvalidUpdateRateException(String message) {
        super(message);
    }
}
