package com.blockpilot.server.blockclock;

import com.blockpilot.server.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Duration;

@RestControllerAdvice
class BlockClockExceptionHandler {

    @ExceptionHandler(BlockClockBusyException.class)
    ResponseEntity<BlockClockBusyResponse> handleBusy(BlockClockBusyException exception) {
        Long seconds = exception.retryAfter().map(Duration::toSeconds).orElse(null);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
            .body(new BlockClockBusyResponse(busyMessage(seconds), seconds));
    }

    @ExceptionHandler(InvalidBlockClockRequestException.class)
    ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidBlockClockRequestException exception) {
        return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
    }

    private static String busyMessage(Long seconds) {
        if (seconds == null) {
            return "The BlockClock is busy. Try again in a moment.";
        }
        return "The BlockClock is busy. Try again in " + seconds + (seconds == 1 ? " second." : " seconds.");
    }
}
