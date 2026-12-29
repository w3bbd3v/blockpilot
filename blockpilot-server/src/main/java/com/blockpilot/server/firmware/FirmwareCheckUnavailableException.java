package com.blockpilot.server.firmware;

class FirmwareCheckUnavailableException extends RuntimeException {

    FirmwareCheckUnavailableException(String message) {
        super(message);
    }

    FirmwareCheckUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
