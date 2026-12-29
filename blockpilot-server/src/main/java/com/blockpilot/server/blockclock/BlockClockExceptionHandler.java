package com.blockpilot.server.blockclock;

import com.blockpilot.server.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Duration;

/**
 * Turns BlockClock failures into HTTP responses. Spring uses the most specific handler, so a busy clock
 * stays 429 and a bad request 400; any other device failure is the device's, not BlockPilot's: 502.
 */
@RestControllerAdvice
class BlockClockExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(BlockClockExceptionHandler.class);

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

    /** The clock is offline, or answered with an error such as 404 for an unknown data tag. */
    @ExceptionHandler(BlockClockException.class)
    ResponseEntity<ErrorResponse> handleDeviceFailure(BlockClockException exception) {
        log.warn("{}{}", exception.getMessage(), exception.getCause() == null ? "" : " (" + exception.getCause() + ")");
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ErrorResponse(exception.getMessage()));
    }

    private static String busyMessage(Long seconds) {
        if (seconds == null) {
            return "The BlockClock is busy. Try again in a moment.";
        }
        return "The BlockClock is busy. Try again in " + seconds + (seconds == 1 ? " second." : " seconds.");
    }
}
