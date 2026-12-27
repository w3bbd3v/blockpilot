package com.blockpilot.server.datasource;

class InvalidDataSourceException extends RuntimeException {

    InvalidDataSourceException(String message) {
        super(message);
    }

    InvalidDataSourceException(String message, Throwable cause) {
        super(message, cause);
    }
}
