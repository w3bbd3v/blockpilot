package com.blockpilot.server.blockclock;

import com.blockpilot.server.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.time.Duration;
import java.util.stream.Stream;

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

    @ParameterizedTest
    @MethodSource("invalidRequests")
    void handleInvalidRequest_returnsBadRequestWithTheReason(InvalidBlockClockRequestException exception) {
        ResponseEntity<ErrorResponse> response = handler.handleInvalidRequest(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse(exception.getMessage()));
    }

    @Test
    void handleDeviceFailure_returnsBadGatewayWithTheReason() {
        var offline = new BlockClockException("Could not reach the BlockClock at http://192.0.2.1",
            new IOException("Connection refused"));

        ResponseEntity<ErrorResponse> response = handler.handleDeviceFailure(offline);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse("Could not reach the BlockClock at http://192.0.2.1"));
    }

    @Test
    void handleDeviceFailure_reportsAnErrorTheClockAnswered() {
        var unknownTag = new BlockClockException("BlockClock responded 404 to /api/pick/bad.tag: {\"error\": \"unknown\"}");

        ResponseEntity<ErrorResponse> response = handler.handleDeviceFailure(unknownTag);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse(unknownTag.getMessage()));
    }

    static Stream<InvalidBlockClockRequestException> invalidRequests() {
        return Stream.of(
            new InvalidDisplayTextException("Text must not be blank"),
            new InvalidUpdateRateException("Update rate must be between 5 and 60 minutes"),
            new InvalidImageException("Image must not be missing"),
            new InvalidCellPositionException("Position must be between 0 and 6"));
    }
}
