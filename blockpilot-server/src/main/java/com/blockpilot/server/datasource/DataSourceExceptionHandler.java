package com.blockpilot.server.datasource;

import com.blockpilot.server.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class DataSourceExceptionHandler {

    @ExceptionHandler(DataSourceNotFoundException.class)
    ResponseEntity<ErrorResponse> handleNotFound(DataSourceNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler(InvalidDataSourceException.class)
    ResponseEntity<ErrorResponse> handleInvalid(InvalidDataSourceException exception) {
        return error(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(UnusableRemoteValueException.class)
    ResponseEntity<ErrorResponse> handleUnusableValue(UnusableRemoteValueException exception) {
        return error(HttpStatus.UNPROCESSABLE_CONTENT, exception);
    }

    @ExceptionHandler(RemoteSourceUnavailableException.class)
    ResponseEntity<ErrorResponse> handleRemoteUnavailable(RemoteSourceUnavailableException exception) {
        return error(HttpStatus.BAD_GATEWAY, exception);
    }

    private static ResponseEntity<ErrorResponse> error(HttpStatus status, RuntimeException exception) {
        return ResponseEntity.status(status).body(new ErrorResponse(exception.getMessage()));
    }
}
