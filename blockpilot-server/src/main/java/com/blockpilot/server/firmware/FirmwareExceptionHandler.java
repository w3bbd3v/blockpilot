package com.blockpilot.server.firmware;

import com.blockpilot.server.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class FirmwareExceptionHandler {

    @ExceptionHandler(FirmwareCheckUnavailableException.class)
    ResponseEntity<ErrorResponse> handleUnavailable(FirmwareCheckUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ErrorResponse(exception.getMessage()));
    }
}
