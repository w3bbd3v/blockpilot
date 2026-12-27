package com.blockpilot.server.datasource;

class UnusableRemoteValueException extends RuntimeException {

    UnusableRemoteValueException(String message) {
        super(message);
    }

    UnusableRemoteValueException(String message, Throwable cause) {
        super(message, cause);
    }
}
