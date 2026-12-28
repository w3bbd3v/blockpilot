package com.blockpilot.server.blockclock;

import com.blockpilot.server.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class BlockClockExceptionHandlerTest {

    private final BlockClockExceptionHandler handler = new BlockClockExceptionHandler();

    @Test
    void handleBusy_returnsTooManyRequestsWithWait() {
        ResponseEntity<BlockClockBusyResponse> response =
            handler.handleBusy(new BlockClockBusyException(Duration.ofSeconds(54)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody())
            .isEqualTo(new BlockClockBusyResponse("The BlockClock is busy. Try again in 54 seconds.", 54L));
    }

    @Test
    void handleBusy_withoutKnownWait_returnsGenericBusyMessage() {
        ResponseEntity<BlockClockBusyResponse> response = handler.handleBusy(new BlockClockBusyException(null));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody())
            .isEqualTo(new BlockClockBusyResponse("The BlockClock is busy. Try again in a moment.", null));
    }

    @Test
    void handleInvalidText_returnsBadRequestWithTheReason() {
        ResponseEntity<ErrorResponse> response =
            handler.handleInvalidText(new InvalidDisplayTextException("Text must not be blank"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse("Text must not be blank"));
    }

    @Test
    void handleInvalidRate_returnsBadRequestWithTheReason() {
        ResponseEntity<ErrorResponse> response =
            handler.handleInvalidRate(new InvalidUpdateRateException("Update rate must be between 5 and 60 minutes"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse("Update rate must be between 5 and 60 minutes"));
    }

    @Test
    void handleInvalidImage_returnsBadRequestWithTheReason() {
        ResponseEntity<ErrorResponse> response =
            handler.handleInvalidImage(new InvalidImageException("Position must be between 0 and 6"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse("Position must be between 0 and 6"));
    }
}
