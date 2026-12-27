package com.blockpilot.server.datasource;

class RemoteSourceUnavailableException extends RuntimeException {

    RemoteSourceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
